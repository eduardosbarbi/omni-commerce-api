import { NavLink, Outlet, useNavigate } from 'react-router-dom'

import { useAuth } from '../auth/useAuth'

export default function AppLayout() {
  const { logout, session } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <NavLink className="brand" to="/services">
          <span className="brand-mark">o</span>
          <span>omni<span className="brand-light">/book</span></span>
        </NavLink>
        <nav className="main-nav" aria-label="Main navigation">
          <NavLink to="/services">Services</NavLink>
          <NavLink to="/appointments">Appointments</NavLink>
        </nav>
        <div className="account">
          <span className="account-email">{session?.email}</span>
          <button className="button button-quiet" onClick={handleLogout}>Sign out</button>
        </div>
      </header>
      <main className="page-content">
        <Outlet />
      </main>
    </div>
  )
}
