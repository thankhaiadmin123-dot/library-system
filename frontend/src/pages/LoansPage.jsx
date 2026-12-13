import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';

const STATUS = {
  BORROWED: 'Đang mượn',
  RETURNED: 'Đã trả'
};

const vnd = (n) => `${n.toLocaleString('vi-VN')} đ`;

export default function LoansPage() {
  const [loans, setLoans] = useState([]);
  const [flash, setFlash] = useState(null);

  const load = useCallback(
    () =>
      api.myLoans()
        .then(setLoans)
        .catch((e) =>
          setFlash({
            type: 'err',
            text: e.message
          })
        ),
    []
  );

  useEffect(() => {
    load();
  }, [load]);

  async function giveBack(loan) {
    setFlash(null);

    try {
      const res = await api.giveBack(loan.id);

      setFlash({
        type: 'ok',
        text:
          res.fine > 0
            ? `Trả sách thành công. Tiền phạt: ${vnd(res.fine)}`
            : 'Trả sách thành công.'
      });

      load();
    } catch (e) {
      setFlash({
        type: 'err',
        text: e.message
      });
    }
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Sách đang mượn</h2>

          <p>
            Theo dõi hạn trả và lịch sử mượn sách của bạn.
          </p>
        </div>
      </div>

      <div className="summary-strip">
        <div>
          <span>Đang mượn</span>

          <strong>
            {loans.filter(l => l.status === 'BORROWED').length}
          </strong>
        </div>

        <div>
          <span>Đã trả</span>

          <strong>
            {loans.filter(l => l.status === 'RETURNED').length}
          </strong>
        </div>

        <div>
          <span>Tiền phạt đang mượn</span>

          <strong>
            {vnd(
              loans
                .filter(l => l.status === 'BORROWED')
                .reduce((sum, l) => sum + l.fine, 0)
            )}
          </strong>
        </div>
      </div>

      {flash && (
        <p
          className={`msg ${flash.type}`}
          role="status"
          data-testid="flash"
        >
          {flash.text}
        </p>
      )}

      <table>
        <thead>
          <tr>
            <th>Tên sách</th>
            <th>Ngày mượn</th>
            <th>Hạn trả</th>
            <th>Trạng thái</th>
            <th>Tiền phạt</th>
            <th />
          </tr>
        </thead>

        <tbody>
          {loans.map((l) => (
            <tr key={l.id} data-testid="loan-row">
              <td className="title">
                {l.bookTitle}
              </td>

              <td>{l.borrowDate}</td>
              <td>{l.dueDate}</td>

              <td data-testid={`status-${l.id}`}>
                <span
                  className={`badge ${
                    l.status === 'BORROWED' ? 'warn' : 'ok'
                  }`}
                >
                  {STATUS[l.status]}
                </span>
              </td>

              <td>
                {l.fine > 0 ? vnd(l.fine) : '—'}
              </td>

              <td>
                {l.status === 'BORROWED' && (
                  <button
                    className="primary small"
                    data-testid={`return-btn-${l.id}`}
                    onClick={() => giveBack(l)}
                  >
                    Trả sách
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {loans.length === 0 && (
        <p
          className="empty"
          data-testid="no-loans"
        >
          Bạn chưa mượn cuốn nào.
          Vào mục Tìm sách để chọn sách cần mượn.
        </p>
      )}
    </section>
  );
}