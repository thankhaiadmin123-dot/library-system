import {
  BrowserRouter,
  Navigate,
  NavLink,
  Route,
  Routes,
  useLocation
} from 'react-router-dom';

import { AuthProvider, useAuth } from './auth.jsx';

import LoginPage from './pages/LoginPage.jsx';
import BooksPage from './pages/BooksPage.jsx';
import LoansPage from './pages/LoansPage.jsx';
import AdminPage from './pages/AdminPage.jsx';
import DashboardPage from './pages/DashboardPage.jsx';

import ThemeControls from './ThemeControls.jsx';

const ROLE_LABEL = {
  ADMIN: 'Quản trị viên',
  LIBRARIAN: 'Thủ thư',
  MEMBER: 'Hội viên'
};

// Bảo vệ các trang cần đăng nhập
function Protected({ staffOnly, children }) {
  const { user, isStaff } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (staffOnly && !isStaff) {
    return <Navigate to="/books" replace />;
  }

  return children;
}

// Giao diện chính
function Shell() {
  const { user, logout, isStaff } = useAuth();

  const location = useLocation();

  return (
    <>
      {user && (
        <header className="topbar">

          {/* Logo */}
          <NavLink
            to="/books"
            className="brand"
            aria-label="Thư viện trực tuyến"
          >
            <span
              className="brand-mark"
              aria-hidden="true"
            >
              <i />
              <i />
              <i />
            </span>

            <span>
              Thư viện
              <span className="brand-sub">
                TRỰC TUYẾN
              </span>
            </span>
          </NavLink>

          {/* Thanh điều hướng */}
          <nav aria-label="Điều hướng chính">

            <NavLink
              to="/books"
              data-testid="nav-books"
            >
              <span
                className="nav-icon nav-search"
                aria-hidden="true"
              />
              Tìm sách
            </NavLink>

            <NavLink
              to="/loans"
              data-testid="nav-loans"
            >
              <span
                className="nav-icon nav-book"
                aria-hidden="true"
              />
              Sách đang mượn
            </NavLink>

            {isStaff && (
              <NavLink
                to="/dashboard"
                data-testid="nav-dashboard"
              >
                <span
                  className="nav-icon nav-dashboard"
                  aria-hidden="true"
                />
                Thống kê
              </NavLink>
            )}

            {isStaff && (
              <NavLink
                to="/admin"
                data-testid="nav-admin"
              >
                <span
                  className="nav-icon nav-admin"
                  aria-hidden="true"
                />
                Quản trị
              </NavLink>
            )}

          </nav>

          {/* Thông tin tài khoản */}
          <div className="who">

            <div className="theme-options">
              <ThemeControls />
            </div>

            <div className="profile">
              <span
                className="avatar"
                aria-hidden="true"
              >
                {user.username.charAt(0).toUpperCase()}
              </span>

              <div
                data-testid="user-badge"
                className="user-badge"
              >
                <strong>{user.username}</strong>
                <small>{ROLE_LABEL[user.role]}</small>
              </div>
            </div>

            <button
              className="ghost"
              data-testid="logout-btn"
              onClick={logout}
            >
              Đăng xuất
            </button>
          </div>

        </header>
      )}

      {/* Nội dung */}
      <main
        className={
          location.pathname === '/login'
            ? 'main-wide'
            : undefined
        }
      >
        <div
          key={location.pathname}
          className="page"
        >
          <Routes>

            <Route
              path="/login"
              element={<LoginPage />}
            />

            <Route
              path="/books"
              element={
                <Protected>
                  <BooksPage />
                </Protected>
              }
            />

            <Route
              path="/loans"
              element={
                <Protected>
                  <LoansPage />
                </Protected>
              }
            />

            <Route
              path="/dashboard"
              element={
                <Protected staffOnly>
                  <DashboardPage />
                </Protected>
              }
            />

            <Route
              path="/admin"
              element={
                <Protected staffOnly>
                  <AdminPage />
                </Protected>
              }
            />

            <Route
              path="*"
              element={
                <Navigate to="/books" replace />
              }
            />

          </Routes>
        </div>
      </main>
    </>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Shell />
      </BrowserRouter>
    </AuthProvider>
  );
}