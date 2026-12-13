const TOKEN_KEY = 'lib_token';
const USER_KEY = 'lib_user';

export const session = {
  token: () => localStorage.getItem(TOKEN_KEY),

  user: () => {
    try {
      return JSON.parse(localStorage.getItem(USER_KEY));
    } catch {
      return null;
    }
  },

  save: (data) => {
    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(
      USER_KEY,
      JSON.stringify({
        username: data.username,
        role: data.role
      })
    );
  },

  clear: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },
};

async function parse(res) {
  if (res.status === 204) return null;

  const data = await res.json().catch(() => null);

  if (!res.ok) {
    const err = new Error(
      data?.message || `Lỗi ${res.status}`
    );
    err.status = res.status;
    throw err;
  }

  return data;
}

async function request(path, { method = 'GET', body } = {}) {
  const headers = {
    'Content-Type': 'application/json'
  };

  const token = session.token();

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  return parse(
    await fetch(`/api${path}`, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined
    })
  );
}

async function upload(path, file) {
  const form = new FormData();
  form.append('file', file);

  const headers = {};
  const token = session.token();

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  return parse(
    await fetch(`/api${path}`, {
      method: 'POST',
      headers,
      body: form
    })
  );
}

export const api = {
  login: (b) =>
    request('/auth/login', { method: 'POST', body: b }),

  register: (b) =>
    request('/auth/register', { method: 'POST', body: b }),

  books: (params) =>
    request(`/books?${new URLSearchParams(params)}`),

  categories: () =>
    request('/books/categories'),

  createBook: (b) =>
    request('/books', { method: 'POST', body: b }),

  updateBook: (id, b) =>
    request(`/books/${id}`, { method: 'PUT', body: b }),

  deleteBook: (id) =>
    request(`/books/${id}`, { method: 'DELETE' }),

  uploadCover: (id, file) =>
    upload(`/books/${id}/cover`, file),

  deleteCover: (id) =>
    request(`/books/${id}/cover`, { method: 'DELETE' }),

  borrow: (bookId) =>
    request('/loans', {
      method: 'POST',
      body: { bookId }
    }),

  giveBack: (id) =>
    request(`/loans/${id}/return`, { method: 'POST' }),

  myLoans: () =>
    request('/loans/my'),

  allLoans: () =>
    request('/loans'),

  users: () =>
    request('/users'),

  setRole: (id, role) =>
    request(`/users/${id}/role`, {
      method: 'PUT',
      body: { role }
    }),

  setActive: (id, active) =>
    request(`/users/${id}/active`, {
      method: 'PUT',
      body: { active }
    }),
};