import { cash, prettyDate, titleCase } from "../lib/formatters.js";

export function Icon({ name, size = 19 }) {
  const p = {
    overview: <><rect x="3" y="3" width="8" height="8" rx="2" /><rect x="13" y="3" width="8" height="5" rx="2" /><rect x="13" y="10" width="8" height="11" rx="2" /><rect x="3" y="13" width="8" height="8" rx="2" /></>,
    trips: <><path d="m21 16-8-5V4.5a2.5 2.5 0 0 0-5 0V11l-5 3v2l8-1 8 1z" /><path d="M8 19h5" /></>,
    expenses: <><rect x="3" y="5" width="18" height="15" rx="3" /><path d="M3 10h18M7 15h4M8 3v4M16 3v4" /></>,
    approvals: <><path d="m5 12 4 4L19 6" /><circle cx="12" cy="12" r="10" /></>,
    reports: <><path d="M4 19V5m0 14h17" /><path d="m7 14 4-4 3 2 6-7" /></>,
    policy: <><path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11" /><path d="m9 12 2 2 4-4" /></>,
    search: <><circle cx="11" cy="11" r="7" /><path d="m20 20-4-4" /></>,
    plus: <><path d="M12 5v14M5 12h14" /></>,
    arrow: <><path d="M5 12h14M13 6l6 6-6 6" /></>,
    download: <><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" /><path d="m7 10 5 5 5-5M12 15V3" /></>,
    logout: <><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><path d="m16 17 5-5-5-5M21 12H9" /></>,
    bell: <><path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9" /><path d="M10 21h4" /></>,
    clock: <><circle cx="12" cy="12" r="10" /><path d="M12 6v6l4 2" /></>,
    pin: <><path d="M20 10c0 5-8 12-8 12S4 15 4 10a8 8 0 1 1 16 0Z" /><circle cx="12" cy="10" r="2.5" /></>,
    calendar: <><rect x="3" y="5" width="18" height="16" rx="3" /><path d="M16 3v4M8 3v4M3 11h18" /></>,
    receipt: <><path d="M4 3h16v18l-3-2-3 2-3-2-3 2-4-2z" /><path d="M8 8h8M8 12h8M8 16h4" /></>,
    chevron: <path d="m9 18 6-6-6-6" />,
    menu: <><path d="M4 6h16M4 12h16M4 18h16" /></>,
    close: <><path d="m18 6-12 12M6 6l12 12" /></>,
    shield: <><path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11" /><path d="M9 12h6M12 9v6" /></>,
    spark: <><path d="m12 3 1.9 5.8L20 11l-6.1 2.2L12 19l-1.9-5.8L4 11l6.1-2.2L12 3Z" /><path d="m19 14 1 2 2 1-2 1-1 2-1-2-2-1 2-1z" /></>,
  };
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{p[name] || p.overview}</svg>;
}

export function Status({ value }) { return <span className={"status status-" + (value || "").toLowerCase().replaceAll("_", "-")}><i />{titleCase(value)}</span>; }

export function Avatar({ name = "Team member", size = "" }) { return <span className={"avatar " + size}>{name.split(" ").filter(Boolean).slice(0, 2).map((part) => part[0]).join("").toUpperCase()}</span>; }

export function Empty({ icon = "receipt", title, detail, action }) { return <div className="empty-state"><span className="empty-icon"><Icon name={icon} size={23} /></span><strong>{title}</strong><p>{detail}</p>{action}</div>; }

export function PageHeading({ eyebrow, title, detail, action }) { return <div className="page-heading"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p className="heading-detail">{detail}</p></div>{action}</div>; }

export function Metric({ icon, label, value, note, tone }) { return <div className="metric-card"><div className={"metric-icon metric-" + tone}><Icon name={icon} size={18} /></div><span className="metric-label">{label}</span><strong className="metric-value">{value}</strong><span className="metric-note">{note}</span><span className={"metric-spark spark-" + tone}><i /><i /><i /><i /><i /><i /><i /></span></div>; }

export function Summary({ icon, tone, label, value }) { return <div><span className={"strip-icon strip-" + tone}><Icon name={icon} size={17} /></span><span><small>{label}</small><strong>{value}</strong></span></div>; }

export function Toolbar({ title, detail, search, setSearch, placeholder, filter, setFilter, statuses }) { return <div className="list-toolbar"><div><h2>{title}</h2><p>{detail}</p></div><div className="toolbar-controls"><label className="search-field"><Icon name="search" size={16} /><input value={search} onChange={(e) => setSearch(e.target.value)} placeholder={placeholder} /></label><select value={filter} onChange={(e) => setFilter(e.target.value)} aria-label="Filter status"><option value="ALL">All status</option>{statuses.map((status) => <option value={status} key={status}>{titleCase(status)}</option>)}</select></div></div>; }

export function ExpenseTable({ expenses, showEmployee = false, compact = false, actions }) {
  if (!expenses.length) return null;
  return <div className={compact ? "data-table-wrap compact-table-wrap" : "data-table-wrap"}><table className="data-table expense-table"><thead><tr><th>CLAIM</th>{showEmployee && <th>EMPLOYEE</th>}<th>TRIP</th><th>DATE</th><th>AMOUNT</th><th>STATUS</th>{!compact && <th />}</tr></thead><tbody>{expenses.map((x) => <tr key={x.id}><td><span className="claim-cell"><i><Icon name="receipt" size={15} /></i><span><strong>{x.category}</strong><small>{x.merchant}{x.policyFlag && <b className="flag-tag">OVER LIMIT</b>}</small></span></span></td>{showEmployee && <td><span className="person-cell"><Avatar name={x.ownerName} size="tiny" />{x.ownerName}</span></td>}<td><span className="trip-cell">{x.tripDestination || "General"}</span></td><td><span className="muted-cell">{prettyDate(x.expenseDate, { day: "numeric", month: "short" })}</span></td><td><strong className="amount-cell">{cash(x.amount)}</strong></td><td><Status value={x.status} /></td>{!compact && <td><div className="row-actions">{actions?.onAction && x.status === "PENDING" && <><button className="row-action approve-action" onClick={() => actions.onAction("/expenses/" + x.id + "/approve", "approve", "Expense claim approved")}>Approve</button><button className="row-action reject-action" onClick={() => actions.onAction("/expenses/" + x.id + "/reject", "reject", "Expense claim declined")}>Decline</button></>}{actions?.onReimburse && x.status === "APPROVED" && <button className="row-action approve-action" onClick={() => actions.onReimburse(x.id)}>Reimburse</button>}{x.receiptUrl && <a className="receipt-link" href={x.receiptUrl} target="_blank" rel="noreferrer" title="Open receipt"><Icon name="arrow" size={15} /></a>}</div></td>}</tr>)}</tbody></table></div>;
}

export function ReportStat({ title, value, note, tone }) { return <div className="report-stat"><span>{title}</span><strong>{value}</strong><small><i className={"stat-dot dot-" + tone} />{note}</small></div>; }
