import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import LoanManagementPage from './LoanManagementPage.jsx';

const ROLES = ['ADMIN', 'LIBRARIAN', 'MEMBER'];

const EMPTY = {
  isbn: '',
  title: '',
  author: '',
  category: '',
  totalCopies: 1,
  description: ''
};

const PAGE_SIZE = 10;

// QUẢN LÝ NGƯỜI DÙNG
function UsersTab() {
  const { user: me } = useAuth();

  const [users, setUsers] = useState([]);
  const [flash, setFlash] = useState(null);

  const load = useCallback(
    () => api.users()
      .then(setUsers)
      .catch((e) =>
        setFlash({ type: 'err', text: e.message })
      ),
    []
  );

  useEffect(() => {
    void load();
  }, [load]);

  const run = async (fn, okText) => {
    setFlash(null);

    try {
      await fn();
      setFlash({ type: 'ok', text: okText });
      void load();
    } catch (e) {
      setFlash({ type: 'err', text: e.message });
    }
  };

  return (
    <>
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
            <th>Tài khoản</th>
            <th>Họ tên</th>
            <th>Email</th>
            <th>Quyền</th>
            <th>Trạng thái</th>
            <th />
          </tr>
        </thead>

        <tbody>
          {users.map((u) => (
            <tr key={u.id} data-testid="user-row">
              <td>{u.username}</td>
              <td>{u.fullName}</td>
              <td>{u.email}</td>

              <td>
                <select
                  data-testid={`role-select-${u.id}`}
                  value={u.role}
                  disabled={u.username === me.username}
                  onChange={(e) =>
                    run(
                      () => api.setRole(u.id, e.target.value),
                      'Đã cập nhật quyền'
                    )
                  }
                >
                  {ROLES.map((r) => (
                    <option key={r} value={r}>
                      {r}
                    </option>
                  ))}
                </select>
              </td>

              <td>
                {u.active ? 'Hoạt động' : 'Đã khóa'}
              </td>

              <td>
                <button
                  type="button"
                  className="ghost small"
                  data-testid={`lock-btn-${u.id}`}
                  disabled={u.username === me.username}
                  onClick={() =>
                    run(
                      () => api.setActive(u.id, !u.active),
                      u.active
                        ? 'Đã khóa tài khoản'
                        : 'Đã mở khóa tài khoản'
                    )
                  }
                >
                  {u.active ? 'Khóa' : 'Mở khóa'}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}

// QUẢN LÝ DANH MỤC SÁCH
function BooksTab() {
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);

  const [books, setBooks] = useState([]);

  const [meta, setMeta] = useState({
    totalPages: 0,
    totalElements: 0
  });

  const [page, setPage] = useState(0);
  const [kw, setKw] = useState('');
  const [query, setQuery] = useState('');
  const [flash, setFlash] = useState(null);
  const [rev, setRev] = useState(0);

  const load = useCallback(
    () => api.books({
      keyword: query,
      page,
      size: PAGE_SIZE
    })
      .then((d) => {
        setBooks(d.content);

        setMeta({
          totalPages: d.totalPages,
          totalElements: d.totalElements
        });
      })
      .catch(() => {}),
    [query, page]
  );

  useEffect(() => {
    void load();
  }, [load]);

  const set = (k) => (e) =>
    setForm({
      ...form,
      [k]: e.target.value
    });

  const search = (e) => {
    e.preventDefault();
    setPage(0);
    setQuery(kw);
  };

  function editBook(book) {
    setFlash(null);
    setEditingId(book.id);

    setForm({
      isbn: book.isbn,
      title: book.title,
      author: book.author,
      category: book.category,
      totalCopies: book.totalCopies,
      description: book.description || ''
    });

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(EMPTY);
    setFlash(null);
  }

  async function submit(e) {
    e.preventDefault();

    if (saving) return;

    setFlash(null);
    setSaving(true);

    try {
      const payload = {
        ...form,
        totalCopies: Number(form.totalCopies)
      };

      const isEditing = editingId !== null;

      if (isEditing) {
        await api.updateBook(editingId, payload);
      } else {
        await api.createBook(payload);
      }

      setFlash({
        type: 'ok',
        text: isEditing
          ? 'Đã cập nhật thông tin sách'
          : 'Đã thêm sách (sách mới nằm ở trang cuối của danh sách)'
      });

      setEditingId(null);
      setForm(EMPTY);
      void load();

    } catch (err) {
      setFlash({
        type: 'err',
        text: err.message
      });
    } finally {
      setSaving(false);
    }
  }

  async function remove(b) {
    setFlash(null);

    try {
      await api.deleteBook(b.id);

      if (editingId === b.id) {
        setEditingId(null);
        setForm(EMPTY);
      }

      setFlash({
        type: 'ok',
        text: 'Đã xóa sách'
      });

      if (books.length === 1 && page > 0) {
        setPage(page - 1);
      } else {
        void load();
      }

    } catch (err) {
      setFlash({
        type: 'err',
        text: err.message
      });
    }
  }

  async function pickCover(b, file) {
    if (!file) return;

    setFlash(null);

    try {
      await api.uploadCover(b.id, file);
      setRev(Date.now());

      setFlash({
        type: 'ok',
        text: 'Đã cập nhật ảnh bìa'
      });

      void load();

    } catch (err) {
      setFlash({
        type: 'err',
        text: err.message
      });
    }
  }

  async function dropCover(b) {
    setFlash(null);

    try {
      await api.deleteCover(b.id);
      setRev(Date.now());

      setFlash({
        type: 'ok',
        text: 'Đã xóa ảnh bìa'
      });

      void load();

    } catch (err) {
      setFlash({
        type: 'err',
        text: err.message
      });
    }
  }

  return (
    <>
      <form className="bookform" onSubmit={submit}>

        <h3>
          {editingId !== null
            ? 'Chỉnh sửa thông tin sách'
            : 'Thêm đầu sách'}
        </h3>

        <label>
          ISBN *
          <input
            aria-label="ISBN"
            data-testid="bk-isbn"
            required
            placeholder="ISBN *"
            value={form.isbn}
            onChange={set('isbn')}
          />
        </label>

        <label>
          Tên sách *
          <input
            aria-label="Tên sách"
            data-testid="bk-title"
            required
            placeholder="Tên sách *"
            value={form.title}
            onChange={set('title')}
          />
        </label>

        <label>
          Tác giả *
          <input
            aria-label="Tác giả"
            data-testid="bk-author"
            required
            placeholder="Tác giả *"
            value={form.author}
            onChange={set('author')}
          />
        </label>

        <label>
          Thể loại *
          <input
            aria-label="Thể loại"
            data-testid="bk-category"
            required
            placeholder="Thể loại *"
            value={form.category}
            onChange={set('category')}
          />
        </label>

        <label>
          Tổng số bản *
          <input
            aria-label="Tổng số bản"
            data-testid="bk-copies"
            type="number"
            min="1"
            required
            value={form.totalCopies}
            onChange={set('totalCopies')}
          />
        </label>

        <label className="wide">
          Giới thiệu sách

          <input
            aria-label="Giới thiệu sách"
            data-testid="bk-desc"
            placeholder="Cốt truyện / giới thiệu (không bắt buộc)"
            value={form.description}
            onChange={set('description')}
          />
        </label>

        <div className="form-actions">
          <button
            type="submit"
            className="primary"
            data-testid="bk-submit"
            disabled={saving}
          >
            {saving
              ? 'Đang lưu...'
              : editingId !== null
                ? 'Lưu thay đổi'
                : 'Thêm sách'}
          </button>

          {editingId !== null && (
            <button
              type="button"
              className="ghost"
              data-testid="bk-cancel"
              disabled={saving}
              onClick={cancelEdit}
            >
              Hủy
            </button>
          )}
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

      <form
        className="toolbar"
        onSubmit={search}
        role="search"
      >
        <input
          aria-label="Tìm trong danh mục"
          data-testid="admin-search"
          placeholder="Tìm trong danh mục: tên sách, tác giả hoặc ISBN"
          value={kw}
          onChange={(e) => setKw(e.target.value)}
        />

        <button
          type="submit"
          className="primary"
          data-testid="admin-search-btn"
        >
          Tìm
        </button>

        <span
          className="muted"
          data-testid="admin-total"
        >
          Tổng cộng {meta.totalElements} sách
        </span>
      </form>

      <table>
        <thead>
          <tr>
            <th>Ảnh bìa</th>
            <th>ISBN</th>
            <th>Tên sách</th>
            <th>Thể loại</th>
            <th>Còn lại</th>
            <th />
          </tr>
        </thead>

        <tbody>
          {books.map((b) => (
            <tr key={b.id} data-testid="admin-book-row">
              <td>
                <div className="cover-cell">
                  {b.hasCover ? (
                    <img
                      className="thumb"
                      src={`/api/books/${b.id}/cover?v=${rev}`}
                      alt=""
                    />
                  ) : (
                    <span className="thumb">
                      {b.title.trim().charAt(0).toUpperCase()}
                    </span>
                  )}

                  <label className="filebtn">
                    Tải ảnh

                    <input
                      type="file"
                      hidden
                      data-testid={`cover-input-${b.id}`}
                      accept="image/png,image/jpeg,image/gif,image/webp"
                      onChange={(e) => {
                        void pickCover(b, e.target.files[0]);
                        e.target.value = '';
                      }}
                    />
                  </label>

                  {b.hasCover && (
                    <button
                      type="button"
                      className="ghost small"
                      onClick={() => dropCover(b)}
                    >
                      Xóa ảnh
                    </button>
                  )}
                </div>
              </td>

              <td>{b.isbn}</td>

              <td className="title">{b.title}</td>

              <td>{b.category}</td>

              <td>
                {b.availableCopies}/{b.totalCopies}
              </td>

              <td>
                <div className="table-actions">
                  <button
                    type="button"
                    className="ghost small"
                    data-testid={`edit-btn-${b.id}`}
                    disabled={saving}
                    onClick={() => editBook(b)}
                  >
                    Sửa
                  </button>

                  <button
                    type="button"
                    className="ghost small danger-button"
                    data-testid={`delete-btn-${b.id}`}
                    disabled={saving}
                    onClick={() => remove(b)}
                  >
                    Xóa
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {books.length === 0 && (
        <p className="empty">
          Không có sách nào phù hợp.
        </p>
      )}

      <div className="pager">
        <button
          type="button"
          className="ghost"
          data-testid="admin-prev"
          disabled={page === 0}
          onClick={() => setPage(page - 1)}
        >
          Trang trước
        </button>

        <span data-testid="admin-page-info">
          Trang {page + 1}/{Math.max(meta.totalPages, 1)}
          {' · '}
          {meta.totalElements} sách
        </span>

        <button
          type="button"
          className="ghost"
          data-testid="admin-next"
          disabled={page + 1 >= meta.totalPages}
          onClick={() => setPage(page + 1)}
        >
          Trang sau
        </button>
      </div>
    </>
  );
}

// TRANG QUẢN TRỊ
export default function AdminPage() {
  const { user } = useAuth();

  const isAdmin = user.role === 'ADMIN';

  const [tab, setTab] = useState(
    isAdmin ? 'users' : 'books'
  );

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Quản trị thư viện</h2>
          <p>
            Quản lý danh mục, phiếu mượn và tài khoản
            theo quyền được cấp.
          </p>
        </div>
      </div>

      <div className="tabs" role="tablist">
        {isAdmin && (
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'users'}
            data-testid="tab-users"
            onClick={() => setTab('users')}
          >
            Người dùng
          </button>
        )}

        <button
          type="button"
          role="tab"
          aria-selected={tab === 'books'}
          data-testid="tab-books"
          onClick={() => setTab('books')}
        >
          Danh mục sách
        </button>

        <button
          type="button"
          role="tab"
          aria-selected={tab === 'loans'}
          data-testid="tab-loans"
          onClick={() => setTab('loans')}
        >
          Phiếu mượn
        </button>
      </div>

      {tab === 'loans'
        ? <LoanManagementPage />
        : tab === 'users' && isAdmin
          ? <UsersTab />
          : <BooksTab />}
    </section>
  );
}
