import { Avatar, Icon } from "../../components/ui.jsx";
export function AuthPage({ mode, setMode, email, setEmail, password, setPassword, fullName, setFullName, department, setDepartment, error, busy, onSubmit, onAccount }) {
  const login = mode === "login";
  return <main className="auth-page"><section className="auth-left"><a className="brand auth-brand" href="#"><span className="brand-mark"><Icon name="trips" size={22} /></span><span>trip<span>ledger</span></span></a>
    <div className="auth-pitch"><div className="eyebrow-light"><span /> BUSINESS TRAVEL, CLEARLY</div><h1>Every trip.<br /><em>Every expense.</em><br />Under control.</h1><p>One calm place to plan business travel, route approvals and close the books.</p>
      <div className="auth-mini-stats"><div><strong>2.4d</strong><span>Average approval</span></div><div><strong>100%</strong><span>Spend visibility</span></div><div><strong>1 place</strong><span>For every trip</span></div></div></div>
    <div className="auth-footer"><span>TRIPLEDGER · TRAVEL OPERATIONS</span><span>BUILT FOR TEAMS THAT MOVE</span></div></section>
    <section className="auth-right"><div className="auth-card"><span className="auth-mobile-mark"><Icon name="trips" size={20} /> TRIPLEDGER</span><div className="auth-card-icon"><Icon name={login ? "overview" : "spark"} size={22} /></div>
      <p className="eyebrow">{login ? "YOUR WORKSPACE" : "JOIN YOUR TEAM"}</p><h2>{login ? "Welcome back" : "Create your account"}</h2><p className="auth-subtitle">{login ? "Sign in to pick up where your team left off." : "Get started with your company travel workspace."}</p>
      {error && <div className={"auth-notice " + (error.startsWith("Account created") ? "notice-success" : "")}>{error}</div>}
      <form className="auth-form" onSubmit={onSubmit}>{!login && <label>Full name<input value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="e.g. Priya Sharma" required /></label>}
        <label>Work email{login ? <div className="input-icon"><span>@</span><input type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@company.com" required /></div> : <input type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@company.com" required />}</label>
        <label>{login ? "Password" : "Create password"}<input type="password" autoComplete={login ? "current-password" : "new-password"} value={password} onChange={(e) => setPassword(e.target.value)} minLength={8} required /></label>
        {!login && <label>Department<input value={department} onChange={(e) => setDepartment(e.target.value)} placeholder="e.g. Engineering" required /></label>}
        {login && <div className="auth-options"><span><i className="secure-dot" /> Secure team workspace</span><span>Session protected</span></div>}
        <button className="btn btn-primary btn-auth" disabled={busy}>{busy ? "Please wait…" : login ? "Sign in to workspace" : "Create account"}<Icon name="arrow" size={17} /></button></form>
      {login && <div className="demo-access"><div className="demo-access-head"><span>DEMO ACCESS</span><span>LOCAL SAMPLE DATA</span></div>
        {[["Alex Morgan", "Admin · Operations", "alex@tripledger.io"], ["Aarav Mehta", "Employee · Sales", "aarav@tripledger.io"]].map(([name, detail, mail]) => <button key={mail} className="demo-account" onClick={() => onAccount(mail)}><Avatar name={name} size="small" /><span><strong>{name}</strong><small>{detail}</small></span><i>Use account</i></button>)}</div>}
      <div className="auth-switch">{login ? "New to TripLedger?" : "Already have an account?"}<button onClick={() => setMode(login ? "register" : "login")}>{login ? "Create an account" : "Sign in"}</button></div></div>
      <div className="auth-right-foot"><Icon name="shield" size={14} /> Your company data stays in your workspace</div></section></main>;
}
