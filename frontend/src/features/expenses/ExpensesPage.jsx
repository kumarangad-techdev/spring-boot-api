import { cash } from "../../lib/formatters.js";
import { Empty, ExpenseTable, Icon, PageHeading, Summary, Toolbar } from "../../components/ui.jsx";
export function ExpensesPage({ expenses, isAdmin, search, setSearch, filter, setFilter, onNew, onAction, onReimburse }) {
  const visible = expenses.filter((x) => (filter === "ALL" || x.status === filter) && (x.category + " " + x.merchant + " " + x.ownerName + " " + x.tripDestination).toLowerCase().includes(search.toLowerCase()));
  return <div className="page-stack"><PageHeading eyebrow="SPEND MANAGEMENT" title="Expenses" detail="Receipts in. Reimbursements out. No loose ends." action={<button className="btn btn-primary" onClick={onNew}><Icon name="plus" size={17} /> Add an expense</button>} />
    <div className="summary-strip"><Summary icon="receipt" tone="violet" label="Total claims" value={expenses.length} /><Summary icon="clock" tone="amber" label="Needs review" value={expenses.filter((x) => x.status === "PENDING").length} /><Summary icon="expenses" tone="teal" label="Reimbursed" value={cash(expenses.filter((x) => x.status === "REIMBURSED").reduce((sum, x) => sum + Number(x.amount), 0))} /><Summary icon="shield" tone="rose" label="Policy flagged" value={expenses.filter((x) => x.policyFlag).length} /></div>
    <div className="panel list-panel"><Toolbar title="Expense register" detail="Receipts and claims attached to every journey." search={search} setSearch={setSearch} placeholder="Search expenses..." filter={filter} setFilter={setFilter} statuses={["PENDING", "APPROVED", "REIMBURSED", "REJECTED"]} />
      {visible.length ? <ExpenseTable expenses={visible} showEmployee={isAdmin} actions={{ onAction, onReimburse }} /> : <Empty icon="receipt" title="No matching expenses" detail="Try a different filter or submit a receipt." action={<button className="btn btn-outline" onClick={onNew}>Add an expense</button>} />}</div>
    <div className="inline-tip"><Icon name="shield" size={17} /><span><strong>Keep your receipts close.</strong> Claims above the category limit are flagged for an extra review. Add a receipt link so finance has everything in one place.</span></div>
  </div>;
}
