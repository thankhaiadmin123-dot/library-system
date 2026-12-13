import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';

const number = (n) =>
  Number(n).toLocaleString('vi-VN');

const money = (n) =>
  number(n) + ' đ';

// Thống kê mượn - trả trong 6 tháng
function monthlyActivity(loans) {
  const now = new Date();

  return Array.from({ length: 6 }, (_, i) => {
    const d = new Date(
      now.getFullYear(),
      now.getMonth() - 5 + i,
      1
    );

    const key =
      d.getFullYear() + '-' +
      String(d.getMonth() + 1).padStart(2, '0');

    return {
      key,
      label: (d.getMonth() + 1) + '/' + d.getFullYear(),

      borrowed: loans.filter(
        l => l.borrowDate?.startsWith(key)
      ).length,

      returned: loans.filter(
        l => l.status === 'RETURNED'
          && l.returnDate?.startsWith(key)
      ).length
    };
  });
}

// Thống kê 5 sách được mượn nhiều nhất
function topBooks(loans) {
  const books = new Map();

  for (const l of loans) {
    const current = books.get(l.bookId) || {
      id: l.bookId,
      title: l.bookTitle,
      count: 0
    };

    current.count += 1;
    books.set(l.bookId, current);
  }

  return [...books.values()]
    .sort((a, b) =>
      b.count - a.count ||
      a.title.localeCompare(b.title, 'vi')
    )
    .slice(0, 5);
}

export default function DashboardPage() {
  const { user } = useAuth();
  const isAdmin = user.role === 'ADMIN';

  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Tải dữ liệu từ backend
  const load = useCallback(async () => {
    setLoading(true);
    setError('');

    try {
      const [books, loans, users] = await Promise.all([
        api.books({
          page: 0,
          size: 1
        }),

        api.allLoans(),

        isAdmin
          ? api.users()
          : Promise.resolve(null)
      ]);

      setData({
        totalBooks: books.totalElements,
        loans,
        users
      });

    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [isAdmin]);

  useEffect(() => {
    load();
  }, [load]);

  // Xử lý dữ liệu thống kê
  const loans = data?.loans || [];

  const borrowed = loans.filter(
    l => l.status === 'BORROWED'
  );

  const returned = loans.filter(
    l => l.status === 'RETURNED'
  );

  const overdue = borrowed.filter(
    l => l.fine > 0
  );

  const fine = list => list.reduce(
    (sum, l) => sum + Number(l.fine || 0),
    0
  );

  const months = monthlyActivity(loans);

  const max = Math.max(
    1,
    ...months.flatMap(
      m => [m.borrowed, m.returned]
    )
  );

  const popular = topBooks(loans);

  const stats = [
    {
      label: 'Đầu sách',
      value: data?.totalBooks || 0
    },

    ...(isAdmin ? [{
      label: 'Hội viên',
      value: (data?.users || []).filter(
        u => u.role === 'MEMBER'
      ).length
    }] : []),

    {
      label: 'Tổng lượt mượn',
      value: loans.length
    },

    {
      label: 'Đang mượn',
      value: borrowed.length
    },

    {
      label: 'Đã trả',
      value: returned.length
    },

    {
      label: 'Quá hạn',
      value: overdue.length,
      danger: true
    }
  ];

  return (
    <section className="dashboard">

      <div className="page-heading">
        <div>
          <h2>Thống kê thư viện</h2>
          <p>
            Tổng quan danh mục và hoạt động mượn – trả sách.
          </p>
        </div>

        <button
          className="ghost"
          onClick={load}
          disabled={loading}
        >
          Làm mới
        </button>
      </div>

      {loading && (
        <p role="status" className="muted">
          Đang tải thống kê...
        </p>
      )}

      {error && (
        <p role="alert" className="msg err">
          Không tải được thống kê: {error}
        </p>
      )}

      {!loading && !error && data && (
        <>
          {/* Thống kê tổng quan */}
          <div className="dashboard-stats">
            {stats.map(s => (
              <div
                key={s.label}
                className="dashboard-stat"
              >
                <span>{s.label}</span>

                <strong
                  className={
                    s.danger ? 'loan-overdue' : ''
                  }
                >
                  {number(s.value)}
                </strong>
              </div>
            ))}
          </div>

          {/* Thống kê tiền phạt */}
          <div className="dashboard-fines">
            <div className="dashboard-stat">
              <span>
                Tiền phạt tạm tính (sách đang mượn)
              </span>

              <strong className="loan-overdue">
                {money(fine(borrowed))}
              </strong>
            </div>

            <div className="dashboard-stat">
              <span>
                Tiền phạt ghi nhận (sách đã trả)
              </span>

              <strong>
                {money(fine(returned))}
              </strong>
            </div>
          </div>

          <div className="dashboard-panels">

            {/* Biểu đồ mượn trả */}
            <div className="dashboard-panel">
              <h3>Hoạt động 6 tháng gần nhất</h3>

              <div className="dashboard-legend">
                <span>
                  <i className="bar-borrow" />
                  Lượt mượn
                </span>

                <span>
                  <i className="bar-return" />
                  Lượt trả
                </span>
              </div>

              {months.map(m => (
                <div
                  className="dashboard-month"
                  key={m.key}
                >
                  <span>{m.label}</span>

                  <div className="dashboard-bars">

                    <div className="dashboard-bar-row">
                      <div className="dashboard-track">
                        <div
                          className="bar-borrow"
                          style={{
                            width:
                              (m.borrowed / max * 100) + '%'
                          }}
                        />
                      </div>

                      <span aria-label="Lượt mượn">
                        {m.borrowed}
                      </span>
                    </div>

                    <div className="dashboard-bar-row">
                      <div className="dashboard-track">
                        <div
                          className="bar-return"
                          style={{
                            width:
                              (m.returned / max * 100) + '%'
                          }}
                        />
                      </div>

                      <span aria-label="Lượt trả">
                        {m.returned}
                      </span>
                    </div>

                  </div>
                </div>
              ))}
            </div>

            {/* Sách được mượn nhiều nhất */}
            <div className="dashboard-panel">
              <h3>Top 5 sách được mượn nhiều nhất</h3>

              <p className="muted">
                Tính trên toàn bộ lịch sử mượn sách
              </p>

              {popular.length === 0 ? (
                <p className="empty">
                  Chưa có dữ liệu mượn sách.
                </p>
              ) : (
                <ol className="dashboard-ranking">
                  {popular.map(b => (
                    <li key={b.id}>
                      <span>{b.title}</span>

                      <strong>
                        {number(b.count)} lượt
                      </strong>
                    </li>
                  ))}
                </ol>
              )}
            </div>

          </div>
        </>
      )}
    </section>
  );
}