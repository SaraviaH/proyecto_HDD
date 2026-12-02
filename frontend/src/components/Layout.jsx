import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  ClipboardList,
  GraduationCap,
  LayoutDashboard,
  LogOut,
  ShieldCheck,
  Users,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const TITLES = {
  '/dashboard': 'Panel Principal',
  '/alumnos': 'Gestión de Alumnos',
  '/usuarios': 'Gestión de Usuarios',
  '/auditoria': 'Registro de Auditoría',
};

export default function Layout() {
  const { session, isAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  const pageTitle = TITLES[location.pathname] || 'Gestión Académica';

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="sidebar-brand-icon">
            <GraduationCap size={22} />
          </div>
          <div>
            <h1>Gestión Académica</h1>
            <span>Panel Administrativo</span>
          </div>
        </div>

        <nav className="sidebar-nav">
          <NavLink
            to="/dashboard"
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            <LayoutDashboard size={18} />
            <span>Dashboard</span>
          </NavLink>

          <NavLink
            to="/alumnos"
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            <GraduationCap size={18} />
            <span>Alumnos</span>
          </NavLink>

          {isAdmin && (
            <>
              <NavLink
                to="/usuarios"
                className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
              >
                <Users size={18} />
                <span>Usuarios</span>
              </NavLink>

              <NavLink
                to="/auditoria"
                className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
              >
                <ClipboardList size={18} />
                <span>Auditoría</span>
              </NavLink>
            </>
          )}
        </nav>

        <div className="sidebar-footer">
          <div className="user-pill">
            <strong>{session?.nombreCompleto || session?.username}</strong>
            <small>
              <ShieldCheck size={12} style={{ verticalAlign: 'middle', marginRight: 4 }} />
              {session?.rol} · @{session?.username}
            </small>
          </div>
          <button type="button" className="btn btn-ghost" onClick={handleLogout}>
            <LogOut size={16} />
            <span>Cerrar sesión</span>
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <h2>{pageTitle}</h2>
          <span className="badge badge-info">{session?.rol}</span>
        </header>
        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
