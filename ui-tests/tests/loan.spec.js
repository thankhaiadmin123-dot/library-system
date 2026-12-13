const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');
const { BooksPage } = require('../pages/BooksPage');
const { LoansPage } = require('../pages/LoansPage');
const { AdminPage } = require('../pages/AdminPage');
const { createMember, createBook, uid } = require('../helpers/api');

async function loginAs(page, { username, password }) {
  const login = new LoginPage(page);
  await login.goto();
  await login.login(username, password);
  await expect(page).toHaveURL(/\/books/);
}

test.describe('Tìm kiếm, mượn, trả sách (UI)', () => {
  test('UI-07 tìm sách theo tên -> chỉ hiện sách khớp', async ({ page }) => {
    const book = await createBook();
    await loginAs(page, await createMember());
    const books = new BooksPage(page);
    await books.search(book.title);
    await expect(books.rows).toHaveCount(1);
    await expect(books.rowByTitle(book.title)).toBeVisible();
  });

  test('UI-08 tìm từ khóa không tồn tại -> hiện thông báo không có kết quả', async ({ page }) => {
    await loginAs(page, await createMember());
    const books = new BooksPage(page);
    await books.search(`khong-co-sach-${uid()}`);
    await expect(books.noResult).toBeVisible();
  });

  test('UI-09 mượn sách -> báo thành công và sách xuất hiện trong "Sách đang mượn"', async ({ page }) => {
    const book = await createBook({ copies: 2 });
    await loginAs(page, await createMember());
    const books = new BooksPage(page);
    await books.search(book.title);
    await books.borrow(book.title);
    await expect(books.flash).toContainText('Mượn sách thành công');
    await expect(books.rowByTitle(book.title)).toContainText('1/2');
    const loans = new LoansPage(page);
    await loans.goto();
    await expect(loans.rowByTitle(book.title)).toContainText('Đang mượn');
  });

  test('UI-10 sách hết bản -> nút Mượn bị vô hiệu hóa', async ({ page }) => {
    const book = await createBook({ copies: 1 });
    const first = await createMember();
    await loginAs(page, first);
    const books = new BooksPage(page);
    await books.search(book.title);
    await books.borrow(book.title);
    await expect(books.flash).toContainText('thành công');
    await books.logout();
    await loginAs(page, await createMember());
    await books.search(book.title);
    await expect(books.rowByTitle(book.title).locator('[data-testid^="borrow-btn-"]')).toBeDisabled();
  });

  test('UI-11 trả sách -> trạng thái chuyển sang "Đã trả"', async ({ page }) => {
    const book = await createBook();
    await loginAs(page, await createMember());
    const books = new BooksPage(page);
    await books.search(book.title);
    await books.borrow(book.title);
    await expect(books.flash).toContainText('thành công');
    const loans = new LoansPage(page);
    await loans.goto();
    await loans.giveBack(book.title);
    await expect(loans.flash).toContainText('Trả sách thành công');
    await expect(loans.rowByTitle(book.title)).toContainText('Đã trả');
  });

  test('UI-12 thủ thư thêm sách ở trang Quản trị -> hội viên tìm thấy sách đó', async ({ page, browser }) => {
    const title = `Sách thủ thư ${uid()}`;
    const login = new LoginPage(page);
    await login.goto();
    await login.login('librarian', 'Lib@12345');
    await login.navAdmin.click();
    const admin = new AdminPage(page);
    await admin.addBook({ isbn: `UI-${uid()}${uid()}`, title, author: 'Tác giả', category: 'UI-Admin', copies: 3 });
    await expect(admin.flash).toContainText('Đã thêm sách');

    const ctx = await browser.newContext();
    const memberPage = await ctx.newPage();
    await loginAs(memberPage, await createMember());
    const books = new BooksPage(memberPage);
    await books.search(title);
    await expect(books.rowByTitle(title)).toBeVisible();
    await ctx.close();
  });
});
