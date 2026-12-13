import { useEffect, useState } from 'react';
import { api } from '../api.js';

const PAGE_SIZE = 10;

const overdue = (l) => l.status === 'BORROWED' && l.fine > 0;
const statusOf = (l) => overdue(l) ? 'OVERDUE' : l.status;

const STATUS = {
  BORROWED: 'Đang mượn',
  RETURNED: 'Đã trả',
  OVERDUE: 'Quá hạn'
};

const money = (n) => Number(n || 0).toLocaleString('vi-VN') + ' đ';
const date = (s) => s ? s.split('-').reverse().join('/') : '—';

export default function LoanManagementPage() {
  const [loans, setLoans] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [returning, setReturning] = useState(null);
  const [error, setError] = useState('');
  const [flash, setFlash] = useState(null);

  async function load() {
    setLoading(true);
    setError('');

    try {
      setLoans(await api.allLoans());
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void load();
  }, []);

  const query = keyword.trim().toLocaleLowerCase('vi-VN');

  const filtered = loans.filter((l) => {
    const match = [l.id, l.bookTitle, l.username].some(
      (v) => String(v ?? '').toLocaleLowerCase('vi-VN').includes(query)
    );

    const matchStatus =
      filter === 'ALL'
      || (filter === 'BORROWED' && l.status === 'BORROWED')
      || statusOf(l) === filter;

    return match && matchStatus;
  });

  const totalPages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages - 1);

  const visible = filtered.slice(
    currentPage * PAGE_SIZE,
    (currentPage + 1) * PAGE_SIZE
  );

  const borrowed = loans.filter((l) => l.status === 'BORROWED');
  const returned = loans.filter((l) => l.status === 'RETURNED');

  async function giveBack(loan) {
    if (returning !== null || loading) return;

    if (!window.confirm(
      `Xác nhận đã nhận lại sách "${loan.bookTitle}" từ ${loan.username}?`
    )) return;

    setReturning(loan.id);
    setFlash(null);

    try {
      const result = await api.giveBack(loan.id);

      setLoans((old) =>
        old.map((l) => l.id === result.id ? result : l)
      );

      setFlash({
        type: 'ok',
        text: 'Đã xác nhận trả sách.'
          + (result.fine > 0 ? ' Tiền phạt: ' + money(result.fine) : '')
      });

      await load();
    } catch (e) {
      setFlash({ type: 'err', text: e.message });
    } finally {
      setReturning(null);
    }
  }

  return (
    <div className="loan-management">
      <div className="summary-strip loan-summary">
        <div>
          <span>Tổng phiếu mượn</span>
          <strong>{loans.length}</strong>
        </div>
        <div>
          <span>Đang mượn</span>
          <strong>{borrowed.length}</strong>
        </div>
        <div>
          <span>Quá hạn</span>
          <strong className="loan-overdue">
            {borrowed.filter(overdue).length}
          </strong>
        </div>
        <div>
          <span>Đã trả</span>
          <strong>{returned.length}</strong>
        </div>
      </div>

      <div className="toolbar loan-toolbar">
        <input
          aria-label="Tìm phiếu mượn"
          placeholder="Tìm mã phiếu, tên sách hoặc tài khoản..."
          value={keyword}
          onChange={(e) => {
            setKeyword(e.target.value);
            setPage(0);
          }}
        />

        <select
          aria-label="Lọc trạng thái"
          value={filter}
          onChange={(e) => {
            setFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="ALL">Tất cả trạng thái</option>
          <option value="BORROWED">Đang mượn</option>
          <option value="OVERDUE">Quá hạn</option>
          <option value="RETURNED">Đã trả</option>
        </select>

        <button
          type="button"
          className="ghost"
          disabled={loading || returning !== null}
          onClick={() => void load()}
        >
          Làm mới
        </button>
      </div>

      {flash && (
        <p role="status" className={`msg ${flash.type}`}>
          {flash.text}
        </p>
      )}

      {error && (
        <p role="alert" className="msg err">
          Không tải được phiếu mượn: {error}
        </p>
      )}

      {loading && (
        <p role="status" className="muted">
          Đang tải dữ liệu...
        </p>
      )}

      {!loading && !error && (
        <>
          <div className="loan-table-wrap">
            <table className="loan-table">
              <thead>
                <tr>
                  <th>Mã phiếu</th>
                  <th>Tên sách</th>
                  <th>Người mượn</th>
                  <th>Ngày mượn</th>
                  <th>Hạn trả</th>
                  <th>Ngày trả</th>
                  <th>Trạng thái</th>
                  <th>Tiền phạt</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {visible.map((l) => {
                  const status = statusOf(l);

                  return (
                    <tr key={l.id}>
                      <td>#{l.id}</td>
                      <td className="title">{l.bookTitle}</td>
                      <td>{l.username}</td>
                      <td>{date(l.borrowDate)}</td>
                      <td className={overdue(l) ? 'loan-overdue' : ''}>
                        {date(l.dueDate)}
                      </td>
                      <td>{date(l.returnDate)}</td>
                      <td>
                        <span className={`badge ${
                          status === 'RETURNED'
                            ? 'ok'
                            : status === 'OVERDUE'
                              ? 'loan-late-badge'
                              : 'warn'
                        }`}>
                          {STATUS[status] || status}
                        </span>
                      </td>
                      <td className={l.fine > 0 ? 'loan-overdue' : ''}>
                        {money(l.fine)}
                      </td>
                      <td>
                        {l.status === 'BORROWED' ? (
                          <button
                            type="button"
                            className="primary small"
                            disabled={returning !== null}
                            onClick={() => void giveBack(l)}
                          >
                            {returning === l.id
                              ? 'Đang xử lý...'
                              : 'Xác nhận trả'}
                          </button>
                        ) : '—'}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>

          {filtered.length === 0 && (
            <p className="empty">Không có phiếu mượn phù hợp.</p>
          )}

          <div className="pager">
            <button
              type="button"
              className="ghost"
              disabled={currentPage === 0}
              onClick={() => setPage(currentPage - 1)}
            >
              Trang trước
            </button>
            <span>
              Trang {currentPage + 1}/{totalPages}
              {' · '}
              {filtered.length} phiếu
            </span>
            <button
              type="button"
              className="ghost"
              disabled={currentPage + 1 >= totalPages}
              onClick={() => setPage(currentPage + 1)}
            >
              Trang sau
            </button>
          </div>
        </>
      )}
    </div>
  );
}
