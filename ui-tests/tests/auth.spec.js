const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');
const { BooksPage } = require('../pages/BooksPage');
const { createMember, uid } = require('../helpers/api');

test.describe('Đăng nhập / đăng ký / phân quyền (UI)', () => {
  test('UI-01 đăng nhập đúng -> vào trang tìm sách và thấy tên người dùng', async ({ page }) => {
    const login = new LoginPage(page);
    await login.goto();
    await login.login('member1', 'Member@123');
    await expect(page).toHaveURL(/\/books/);
    await expect(login.userBadge).toContainText('member1');
  });

  test('UI-02 đăng nhập sai mật khẩu -> hiện thông báo lỗi, ở lại trang đăng nhập', async ({ page }) => {
    const login = new LoginPage(page);
    await login.goto();
    await login.login('member1', 'sai-mat-khau');
    await expect(login.error).toContainText('Sai tên đăng nhập hoặc mật khẩu');
    await expect(page).toHaveURL(/\/login/);
  });

  test('UI-03 chưa đăng nhập mà vào /books -> chuyển về /login', async ({ page }) => {
    await page.goto('/books');
    await expect(page).toHaveURL(/\/login/);
  });

  test('UI-04 đăng ký tài khoản mới -> tự đăng nhập', async ({ page }) => {
    const name = `ui${uid()}`;
    const login = new LoginPage(page);
    await login.goto();
    await login.register({ username: name, password: 'Pass@123', fullName: 'Người Mới', email: `${name}@test.vn` });
    await expect(page).toHaveURL(/\/books/);
    await expect(login.userBadge).toContainText(name);
  });

  test('UI-05 hội viên không thấy mục Quản trị và bị chặn khi vào /admin', async ({ page }) => {
    const login = new LoginPage(page);
    await login.goto();
    await login.login('member1', 'Member@123');
    await expect(page).toHaveURL(/\/books/);              // chờ đăng nhập xong
    await expect(login.userBadge).toContainText('member1');
    await expect(login.navAdmin).toHaveCount(0);
    await page.goto('/admin');
    await expect(page).toHaveURL(/\/books/);
  });

  test('UI-06 đăng xuất -> quay về trang đăng nhập và không còn truy cập được /books', async ({ page }) => {
    const m = await createMember();
    const login = new LoginPage(page);
    await login.goto();
    await login.login(m.username, m.password);
    await expect(page).toHaveURL(/\/books/);              // chờ đăng nhập xong
    await login.logout();
    await expect(page).toHaveURL(/\/login/);
    await page.goto('/books');
    await expect(page).toHaveURL(/\/login/);
  });
});