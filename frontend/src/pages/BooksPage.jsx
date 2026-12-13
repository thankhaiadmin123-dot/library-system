import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import Cover from '../Cover.jsx';

const stockClass = (n) =>
  n === 0 ? 'out' : n <= 1 ? 'warn' : 'ok';

export default function BooksPage() {
  const [kw, setKw] = useState('');
  const [cat, setCat] = useState('');

  const [query, setQuery] = useState({
    keyword: '',
    category: '',
    page: 0
  });

  const [data, setData] = useState({
    content: [],
    totalPages: 0,
    totalElements: 0
  });

  const [cats, setCats] = useState([]);
  const [flash, setFlash] = useState(null);

  const [view, setView] = useState(
    () => localStorage.getItem('lib_view') || 'cards'
  );

  const [open, setOpen] = useState(null);

  const load = useCallback(async () => {
    try {
      setData(
        await api.books({ ...query, size: 8 })
      );
    } catch (e) {
      setFlash({ type: 'err', text: e.message });
    }
  }, [query]);

  useEffect(() => {
    void load();
  }, [load]);

  useEffect(() => {
    api.categories().then(setCats).catch(() => {});
  }, []);

  useEffect(() => {
    if (!open) return undefined;

    const onKey = (e) => {
      if (e.key === 'Escape') {
        setOpen(null);
      }
    };

    window.addEventListener('keydown', onKey);

    return () => {
      window.removeEventListener('keydown', onKey);
    };
  }, [open]);

  const search = (e) => {
    e.preventDefault();

    setQuery({
      keyword: kw,
      category: cat,
      page: 0
    });
  };

  const changeView = (v) => {
    setView(v);
    localStorage.setItem('lib_view', v);
  };

  async function borrow(book) {
    setFlash(null);

    try {
      const loan = await api.borrow(book.id);

      setFlash({
        type: 'ok',
        text: `Mượn sách thành công. Hạn trả: ${loan.dueDate}`
      });

      void load();
    } catch (e) {
      setFlash({
        type: 'err',
        text: e.message
      });
    }
  }

  const shown = open
    ? data.content.find((x) => x.id === open.id) || open
    : null;

  const stock = (b) => (
    <span
      className={`badge ${stockClass(b.availableCopies)}`}
      data-testid={`stock-${b.id}`}
    >
      {b.availableCopies}/{b.totalCopies}
    </span>
  );

  const borrowBtn = (b) => (
    <button
      type="button"
      className="primary small"
      data-testid={`borrow-btn-${b.id}`}
      disabled={b.availableCopies === 0}
      onClick={(e) => {
        e.stopPropagation();
        void borrow(b);
      }}
    >
      {b.availableCopies === 0 ? 'Hết sách' : 'Mượn'}
    </button>
  );

  const titleBtn = (b) => (
    <button
      type="button"
      className="titlebtn"
      onClick={(e) => {
        e.stopPropagation();
        setOpen(b);
      }}
    >
      {b.title}
    </button>
  );

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Khám phá sách</h2>
          <p>Tìm cuốn sách phù hợp với bạn.</p>
        </div>

        <span className="catalog-count">
          {data.totalElements} đầu sách
        </span>
      </div>

      <form
        className="toolbar"
        onSubmit={search}
        role="search"
      >
        <input
          aria-label="Tìm kiếm sách"
          data-testid="search-input"
          placeholder="Tên sách, tác giả hoặc ISBN"
          value={kw}
          onChange={(e) => setKw(e.target.value)}
        />

        <select
          aria-label="Lọc thể loại"
          data-testid="category-select"
          value={cat}
          onChange={(e) => setCat(e.target.value)}
        >
          <option value="">Mọi thể loại</option>

          {cats.map((c) => (
            <option key={c} value={c}>
              {c}
            </option>
          ))}
        </select>

        <button
          type="submit"
          className="primary"
          data-testid="search-btn"
        >
          Tìm
        </button>

        <div className="viewtoggle">
          <button
            type="button"
            data-testid="view-cards"
            aria-pressed={view === 'cards'}
            onClick={() => changeView('cards')}
          >
            Thẻ
          </button>

          <button
            type="button"
            data-testid="view-table"
            aria-pressed={view === 'table'}
            onClick={() => changeView('table')}
          >
            Bảng
          </button>
        </div>
      </form>

      {flash && (
        <p
          className={`msg ${flash.type}`}
          role="status"
          data-testid="flash"
        >
          {flash.text}
        </p>
      )}

      {view === 'cards' ? (
        <div className="cards">
          {data.content.map((b) => (
            <article
              key={b.id}
              className="card"
              data-testid="book-row"
              onClick={() => setOpen(b)}
            >
              <Cover book={b} />

              <div className="card-body">
                <h3 className="card-title">
                  {titleBtn(b)}
                </h3>

                <p className="meta">
                  {b.author}
                </p>

                <p className="meta book-category">
                  {b.category} · ISBN {b.isbn}
                </p>

                {b.description && (
                  <p className="blurb">
                    {b.description}
                  </p>
                )}
              </div>

              <div className="card-foot">
                {stock(b)}
                {borrowBtn(b)}
              </div>
            </article>
          ))}
        </div>
      ) : (
        <table>
          <thead>
            <tr>
              <th>ISBN</th>
              <th>Tên sách</th>
              <th>Tác giả</th>
              <th>Thể loại</th>
              <th>Còn lại</th>
              <th />
            </tr>
          </thead>

          <tbody>
            {data.content.map((b) => (
              <tr key={b.id} data-testid="book-row">
                <td>{b.isbn}</td>

                <td className="title">
                  {titleBtn(b)}
                </td>

                <td>{b.author}</td>
                <td>{b.category}</td>
                <td>{stock(b)}</td>
                <td>{borrowBtn(b)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {data.content.length === 0 && (
        <p className="empty" data-testid="no-result">
          Không tìm thấy sách phù hợp.
          Thử từ khóa khác hoặc bỏ bộ lọc thể loại.
        </p>
      )}

      <div className="pager">
        <button
          type="button"
          className="ghost"
          data-testid="prev-page"
          disabled={query.page === 0}
          onClick={() =>
            setQuery({
              ...query,
              page: query.page - 1
            })
          }
        >
          Trang trước
        </button>

        <span data-testid="page-info">
          Trang {query.page + 1}/
          {Math.max(data.totalPages, 1)} · {data.totalElements} sách
        </span>

        <button
          type="button"
          className="ghost"
          data-testid="next-page"
          disabled={query.page + 1 >= data.totalPages}
          onClick={() =>
            setQuery({
              ...query,
              page: query.page + 1
            })
          }
        >
          Trang sau
        </button>
      </div>

      {shown && (
        <div className="overlay">
          <button
            type="button"
            className="modal-backdrop"
            aria-label="Đóng chi tiết sách"
            tabIndex={-1}
            onClick={() => setOpen(null)}
          />
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="detail-title"
            data-testid="book-detail"
          >
            <button
              type="button"
              className="modal-x"
              aria-label="Đóng"
              data-testid="detail-close"
              onClick={() => setOpen(null)}
            >
              ×
            </button>

            <Cover book={shown} big />

            <div className="modal-body">
              <p className="eyebrow">
                {shown.category}
              </p>

              <h3 id="detail-title" className="modal-title">
                {shown.title}
              </h3>

              <p className="meta">
                Tác giả: <b>{shown.author}</b>
              </p>

              <dl className="facts">
                <div>
                  <dt>ISBN</dt>
                  <dd>{shown.isbn}</dd>
                </div>

                <div>
                  <dt>Còn lại</dt>
                  <dd>
                    <span className={`badge ${stockClass(shown.availableCopies)}`}>
                      {shown.availableCopies}/{shown.totalCopies}
                    </span>
                  </dd>
                </div>
              </dl>

              <h4 className="story-h">
                Cốt truyện / Nội dung
              </h4>

              <p className="story">
                {shown.description ||
                  'Cuốn sách này chưa có phần giới thiệu.'}
              </p>

              <div className="modal-actions">
                <button
                  type="button"
                  className="primary"
                  data-testid="detail-borrow"
                  disabled={shown.availableCopies === 0}
                  onClick={() => void borrow(shown)}
                >
                  {shown.availableCopies === 0
                    ? 'Hết sách'
                    : 'Mượn cuốn này'}
                </button>

                <button
                  type="button"
                  className="ghost"
                  onClick={() => setOpen(null)}
                >
                  Đóng
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
