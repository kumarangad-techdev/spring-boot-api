import { useCallback, useEffect, useMemo, useState } from "react";
import { request, titleCase } from "./lib/formatters.js";
import { Avatar, Icon } from "./components/ui.jsx";
import { Modal, TripForm, ExpenseForm } from "./components/RequestModals.jsx";
import { AuthPage } from "./features/auth/AuthPage.jsx";
import { Overview } from "./features/dashboard/Overview.jsx";
import { TripsPage } from "./features/trips/TripsPage.jsx";
import { ExpensesPage } from "./features/expenses/ExpensesPage.jsx";
import { ApprovalsPage } from "./features/approvals/ApprovalsPage.jsx";
import { ReportsPage } from "./features/reports/ReportsPage.jsx";
import { PoliciesPage } from "./features/policies/PoliciesPage.jsx";

export default function App() {
  const [user, setUser] = useState(null), [checked, setChecked] = useState(false), [page, setPage] = useState("overview");
  const [mode, setMode] = useState("login"), [email, setEmail] = useState("alex@tripledger.io"), [password, setPassword] = useState("Travel@123");
  const [fullName, setFullName] = useState(""), [department, setDepartment] = useState("Operations"), [authError, setAuthError] = useState(""), [authBusy, setAuthBusy] = useState(false);
  const [data, setData] = useState({ dashboard: null, trips: [], expenses: [], approvals: { trips: [], expenses: [] }, reports: null, policies: [] });
  const [busy, setBusy] = useState(false), [search, setSearch] = useState(""), [filter, setFilter] = useState("ALL"), [modal, setModal] = useState(""), [toast, setToast] = useState(""), [mobileNav, setMobileNav] = useState(false);
  const isAdmin = user?.role === "ADMIN" || user?.role === "MANAGER";
  const nav = useMemo(() => [
    { id: "overview", label: "Overview", icon: "overview", section: "WORKSPACE" },
    { id: "trips", label: isAdmin ? "Trips" : "My trips", icon: "trips", section: "WORKSPACE" },
    { id: "expenses", label: "Expenses", icon: "expenses", section: "WORKSPACE" },
    ...(isAdmin ? [{ id: "approvals", label: "Approvals", icon: "approvals", section: "MANAGE", count: data.approvals.trips.length + data.approvals.expenses.length }] : []),
    { id: "reports", label: "Reports", icon: "reports", section: "MANAGE" },
    { id: "policies", label: "Travel policy", icon: "policy", section: "MANAGE" },
  ], [isAdmin, data.approvals]);
  const refresh = useCallback(async () => {
    if (!user) return;
    setBusy(true);
    const paths = ["/dashboard", "/trips", "/expenses", "/approvals", "/reports", "/policies"];
    const results = await Promise.allSettled(paths.map((path) => request(path)));
    setData((old) => ({
      dashboard: results[0].status === "fulfilled" ? results[0].value : old.dashboard,
      trips: results[1].status === "fulfilled" ? results[1].value : old.trips,
      expenses: results[2].status === "fulfilled" ? results[2].value : old.expenses,
      approvals: results[3].status === "fulfilled" ? results[3].value : { trips: [], expenses: [] },
      reports: results[4].status === "fulfilled" ? results[4].value : old.reports,
      policies: results[5].status === "fulfilled" ? results[5].value : old.policies,
    }));
    setBusy(false);
  }, [user]);
  useEffect(() => { request("/auth/me").then(setUser).catch(() => setUser(null)).finally(() => setChecked(true)); }, []);
  useEffect(() => { refresh(); }, [refresh]);
  useEffect(() => { if (!toast) return; const id = setTimeout(() => setToast(""), 3600); return () => clearTimeout(id); }, [toast]);

  async function authenticate(event) {
    event.preventDefault(); setAuthBusy(true); setAuthError("");
    try {
      const result = await request("/auth/" + (mode === "login" ? "login" : "register"), {
        method: "POST", body: JSON.stringify(mode === "login" ? { email, password } : { email, password, fullName, department }),
      });
      if (mode === "login") { setUser(result); setPage("overview"); }
      else { setMode("login"); setAuthError("Account created. Sign in with your new credentials."); }
    } catch (error) { setAuthError(error.message); } finally { setAuthBusy(false); }
  }
  async function signOut() {
    try { await request("/auth/logout", { method: "POST" }); } catch {}
    setUser(null); setData({ dashboard: null, trips: [], expenses: [], approvals: { trips: [], expenses: [] }, reports: null, policies: [] });
    setEmail("alex@tripledger.io"); setPassword("Travel@123");
  }
  async function perform(path, options, success) {
    try { await request(path, options); setModal(""); setToast(success); await refresh(); }
    catch (error) { setToast(error.message); }
  }
  function decide(path, action, success) {
    const note = action === "reject" ? window.prompt("Add a short reason for the audit trail:") : "";
    if (action === "reject" && !note?.trim()) return;
    return perform(path, { method: "POST", ...(["reject", "approve"].includes(action) ? { body: JSON.stringify({ note: note?.trim() || "" }) } : {}) }, success);
  }
  function visit(id) { setPage(id); setMobileNav(false); setSearch(""); setFilter("ALL"); }

  if (!checked) return <div className="startup"><span className="brand-mark"><Icon name="trips" size={22} /></span><div className="loading-orbit" /></div>;
  if (!user) return <AuthPage mode={mode} setMode={setMode} email={email} setEmail={setEmail} password={password} setPassword={setPassword}
    fullName={fullName} setFullName={setFullName} department={department} setDepartment={setDepartment} error={authError} busy={authBusy}
    onSubmit={authenticate} onAccount={(mail) => { setEmail(mail); setPassword("Travel@123"); }} />;

  const dashboard = data.dashboard || {};
  const exportCsv = () => {
    const rows = [["Date", "Employee", "Department", "Trip", "Category", "Merchant", "Amount", "Status"],
      ...data.expenses.map((item) => [item.expenseDate, item.ownerName, item.department, item.tripDestination, item.category, item.merchant, item.amount, item.status])];
    const csv = rows.map((row) => row.map((cell) => '"' + String(cell ?? "").replaceAll('"', '""') + '"').join(",")).join("\n");
    const link = document.createElement("a"); link.href = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8" }));
    link.download = "tripledger-expenses.csv"; link.click(); URL.revokeObjectURL(link.href);
  };
  return <div className="app-shell">
    <aside className={"sidebar " + (mobileNav ? "sidebar-open" : "")}>
      <a className="brand" href="#" onClick={(e) => { e.preventDefault(); visit("overview"); }}><span className="brand-mark"><Icon name="trips" size={21} /></span><span>trip<span>ledger</span></span></a>
      <div className="workspace-switch"><span className="workspace-avatar">N</span><span><strong>Northstar Studio</strong><small>Business workspace</small></span><Icon name="chevron" size={15} /></div>
      <nav className="side-nav">{["WORKSPACE", "MANAGE"].map((section) => <div className="nav-section" key={section}><span className="nav-section-label">{section}</span>
        {nav.filter((item) => item.section === section).map((item) => <button key={item.id} className={"nav-link " + (page === item.id ? "nav-active" : "")} onClick={() => visit(item.id)}><Icon name={item.icon} size={18} /><span>{item.label}</span>{item.count > 0 && <b className="nav-count">{item.count}</b>}</button>)}</div>)}</nav>
      <div className="sidebar-bottom"><div className="policy-nudge"><span className="nudge-icon"><Icon name="spark" size={17} /></span><strong>Travel, in policy.</strong><p>Every receipt and request follows your team's guardrails.</p><button onClick={() => visit("policies")}>View travel policy <Icon name="arrow" size={14} /></button></div>
        <div className="sidebar-user"><Avatar name={user.fullName} /><span><strong>{user.fullName}</strong><small>{titleCase(user.role)} · {user.department}</small></span><button title="Sign out" onClick={signOut}><Icon name="logout" size={17} /></button></div></div>
    </aside>
    {mobileNav && <button className="mobile-scrim" onClick={() => setMobileNav(false)} aria-label="Close navigation" />}
    <main className="main-panel"><header className="topbar"><button className="icon-button mobile-menu" onClick={() => setMobileNav(true)} aria-label="Open navigation"><Icon name="menu" /></button>
      <div className="breadcrumbs"><span>Workspace</span><Icon name="chevron" size={13} /><strong>{nav.find((item) => item.id === page)?.label || "Overview"}</strong></div>
      <div className="topbar-right"><div className="live-indicator"><i />{new Intl.DateTimeFormat("en-IN", { weekday: "short", day: "numeric", month: "short" }).format(new Date())}</div>{isAdmin && <span className="role-chip"><Icon name="shield" size={14} /> Admin view</span>}<span className="topbar-divider" /><button className="icon-button notification-button" title="Pending approvals" onClick={() => isAdmin && visit("approvals")}><Icon name="bell" size={18} />{isAdmin && dashboard.pendingCount > 0 && <i />}</button><Avatar name={user.fullName} size="small" /></div>
    </header>
    {toast && <div className="toast"><span><Icon name="spark" size={16} /></span>{toast}<button onClick={() => setToast("")}><Icon name="close" size={15} /></button></div>}
    <div className="page-content">
      {page === "overview" && <Overview user={user} dashboard={dashboard} isAdmin={isAdmin} busy={busy} onVisit={visit} onNewTrip={() => setModal("trip")} onNewExpense={() => setModal("expense")} />}
      {page === "trips" && <TripsPage trips={data.trips} isAdmin={isAdmin} search={search} setSearch={setSearch} filter={filter} setFilter={setFilter} onNew={() => setModal("trip")} onAction={decide} onComplete={(id) => perform("/trips/" + id + "/complete", { method: "POST" }, "Trip marked complete")} />}
      {page === "expenses" && <ExpensesPage expenses={data.expenses} isAdmin={isAdmin} search={search} setSearch={setSearch} filter={filter} setFilter={setFilter} onNew={() => setModal("expense")} onAction={decide} onReimburse={(id) => perform("/expenses/" + id + "/reimburse", { method: "POST" }, "Expense marked as reimbursed")} />}
      {page === "approvals" && isAdmin && <ApprovalsPage approvals={data.approvals} onAction={decide} onVisit={visit} />}
      {page === "reports" && <ReportsPage reports={data.reports} expenses={data.expenses} onExport={exportCsv} />}
      {page === "policies" && <PoliciesPage policies={data.policies} />}
    </div>
    <footer className="page-footer"><span>TRIPLEDGER <i>·</i> TRAVEL OPERATIONS</span><span><i className="footer-dot" /> All systems operational</span></footer></main>
    {modal && <Modal title={modal === "trip" ? "Plan a business trip" : "Submit an expense"} subtitle={modal === "trip" ? "Tell your manager where you're heading and why." : "Add the details from your receipt. Your claim will go to review."} onClose={() => setModal("")}>
      {modal === "trip" ? <TripForm onSubmit={(body) => perform("/trips", { method: "POST", body: JSON.stringify(body) }, "Trip request sent for approval")} /> : <ExpenseForm trips={data.trips.filter((trip) => trip.status === "APPROVED")} onSubmit={(body) => perform("/expenses", { method: "POST", body: JSON.stringify(body) }, "Expense submitted for review")} />}
    </Modal>}
  </div>;
}
