// Dữ liệu test độc lập: mỗi test tự tạo hội viên / sách riêng qua API nên chạy lại được nhiều lần.
const API = process.env.API_URL || 'http://localhost:8080';

const uid = () => Math.random().toString(36).slice(2, 10);

async function call(path, { method = 'GET', token, body } = {}) {
  const res = await fetch(`${API}${path}`, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  if (!res.ok) throw new Error(`${method} ${path} -> ${res.status} ${text}`);
  return text ? JSON.parse(text) : null;
}

async function login(username, password) {
  return (await call('/api/auth/login', { method: 'POST', body: { username, password } })).token;
}

async function createMember() {
  const username = `ui${uid()}`;
  const password = 'Pass@123';
  await call('/api/auth/register', {
    method: 'POST',
    body: { username, password, fullName: `UI ${username}`, email: `${username}@test.vn` },
  });
  return { username, password };
}

async function createBook({ copies = 2, category = 'UI-Test' } = {}) {
  const token = await login('librarian', 'Lib@12345');
  const title = `Sách UI ${uid()}`;
  const book = await call('/api/books', {
    method: 'POST',
    token,
    body: { isbn: `UI-${uid()}${uid()}`, title, author: 'Tác giả UI', category, totalCopies: copies },
  });
  return { id: book.id, title };
}

module.exports = { uid, createMember, createBook };
