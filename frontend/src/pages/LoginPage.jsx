import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';

const svg = {
  viewBox: '0 0 24 24',
  width: 18,
  height: 18,
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 1.8,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
  'aria-hidden': true
};

const IUser = () => (
  <svg {...svg}>
    <circle cx="12" cy="8" r="4" />
    <path d="M4 21c0-4 4-6 8-6s8 2 8 6" />
  </svg>
);

const ILock = () => (
  <svg {...svg}>
    <rect x="4" y="11" width="16" height="10" rx="2" />
    <path d="M8 11V8a4 4 0 0 1 8 0v3" />
  </svg>
);

const IMail = () => (
  <svg {...svg}>
    <rect x="3" y="5" width="18" height="14" rx="2" />
    <path d="m3 7 9 6 9-6" />
  </svg>
);

const IId = () => (
  <svg {...svg}>
    <rect x="3" y="5" width="18" height="14" rx="2" />
    <circle cx="9" cy="11" r="2" />
    <path d="M14 10h4M14 14h4M6 16c.6-1.5 1.7-2 3-2s2.4.5 3 2" />
  </svg>
);

const IEye = () => (
  <svg {...svg}>
    <path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Z" />
    <circle cx="12" cy="12" r="3" />
  </svg>
);

const IEyeOff = () => (
  <svg {...svg}>
    <path d="M3 3l18 18M10.6 6.1A9.8 9.8 0 0 1 12 5c6 0 10 7 10 7a17 17 0 0 1-3.2 3.9M6.6 6.7C3.9 8.5 2 12 2 12s4 7 10 7c1.6 0 3-.4 4.3-1" />
  </svg>
);

const IBook = () => (
  <svg {...svg} width="22" height="22">
    <path d="M4 5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2V5Z" />
    <path d="M4 19V5M9 7h6" />
  </svg>
);

const DEMO = [
  { label: 'Hội viên', u: 'member1', p: 'Member@123' },
  { label: 'Thủ thư', u: 'librarian', p: 'Lib@12345' },
  { label: 'Quản trị', u: 'admin', p: 'Admin@123' }
];

export default function LoginPage() {
  const { user, login } = useAuth();
  const [mode, setMode] = useState('login');
  const [f, setF] = useState({
    username: '',
    password: '',
    fullName: '',
    email: ''
  });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [show, setShow] = useState(false);

  if (user) return <Navigate to="/books" replace />;

  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const registering = mode === 'register';

  async function submit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);

    try {
      if (registering) {
        await api.register(f);
      }

      login(
        await api.login({
          username: f.username,
          password: f.password
        })
      );
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  const fill = (d) => {
    setMode('login');
    setF({ ...f, username: d.u, password: d.p });
    setError('');
  };

  return (
    <section className="lg">
      <div className="lg-left">
        <div className="lg-brand">
          <span className="lg-logo"><IBook /></span>
          Thư viện trực tuyến
        </div>

        <div className="lg-intro">
          <h1 className="lg-title">
            Mỗi trang sách,
            <br />
            một chân trời.
          </h1>
          <p className="lg-text">
            Khám phá, mượn và theo dõi những cuốn sách
            yêu thích của bạn tại một nơi.
          </p>
        </div>

        <div className="library-art" aria-hidden="true">
          <div className="art-book art-one"><span>VĂN HỌC</span></div>
          <div className="art-book art-two"><span>TRI THỨC</span></div>
          <div className="art-book art-three"><span>KHÁM PHÁ</span></div>
        </div>
      </div>

      <div className="lg-right">
        <form className="lg-card" onSubmit={submit}>
          <h2 className="lg-h">
            {registering ? 'Tạo tài khoản hội viên' : 'Chào mừng trở lại'}
          </h2>
          <p className="lg-sub">
            {registering
              ? 'Điền thông tin để bắt đầu mượn sách.'
              : 'Đăng nhập để tìm và mượn sách.'}
          </p>

          <label className="lg-field">
            Tên đăng nhập
            <span className="lg-input">
              <IUser />
              <input
                data-testid="username"
                value={f.username}
                onChange={set('username')}
                autoComplete="username"
                placeholder="Nhập tên đăng nhập"
              />
            </span>
          </label>

          {registering && (
            <>
              <label className="lg-field">
                Họ và tên
                <span className="lg-input">
                  <IId />
                  <input
                    data-testid="fullName"
                    value={f.fullName}
                    onChange={set('fullName')}
                    placeholder="Nguyễn Văn A"
                  />
                </span>
              </label>
              <label className="lg-field">
                Email
                <span className="lg-input">
                  <IMail />
                  <input
                    data-testid="email"
                    type="email"
                    value={f.email}
                    onChange={set('email')}
                    placeholder="ban@example.com"
                  />
                </span>
              </label>
            </>
          )}

          <label className="lg-field">
            Mật khẩu
            <span className="lg-input">
              <ILock />
              <input
                data-testid="password"
                type={show ? 'text' : 'password'}
                value={f.password}
                onChange={set('password')}
                autoComplete={registering ? 'new-password' : 'current-password'}
                placeholder="••••••••"
              />
              <button
                type="button"
                className="lg-eye"
                aria-label={show ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
                onClick={() => setShow(!show)}
              >
                {show ? <IEyeOff /> : <IEye />}
              </button>
            </span>
          </label>

          {error && (
            <p className="lg-error" role="alert" data-testid="error-msg">
              {error}
            </p>
          )}

          <button
            type="submit"
            className="lg-submit"
            disabled={busy}
            data-testid={registering ? 'register-btn' : 'login-btn'}
          >
            {registering ? 'Tạo tài khoản' : 'Đăng nhập'}
          </button>

          <button
            type="button"
            className="lg-switch"
            data-testid="toggle-mode"
            onClick={() => {
              setMode(registering ? 'login' : 'register');
              setError('');
            }}
          >
            {registering
              ? 'Đã có tài khoản? Đăng nhập'
              : 'Chưa có tài khoản? Đăng ký'}
          </button>

          {!registering && (
            <div className="lg-demo">
              <span>Tài khoản thử nghiệm</span>
              <div>
                {DEMO.map((d) => (
                  <button
                    key={d.u}
                    type="button"
                    className="lg-chip"
                    onClick={() => fill(d)}
                  >
                    {d.label}
                  </button>
                ))}
              </div>
            </div>
          )}
        </form>
      </div>
    </section>
  );
}
