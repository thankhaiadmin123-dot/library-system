const { test, expect } = require('@playwright/test');

const { LoginPage } = require('../pages/LoginPage');
const { BooksPage } = require('../pages/BooksPage');
const { AdminPage } = require('../pages/AdminPage');
const { DashboardPage } = require('../pages/DashboardPage');

const {
  createBook,
  createMember,
  uid
} = require('../helpers/api');

async function loginAs(page, username, password) {
  const login = new LoginPage(page);

  await login.goto();
  await login.login(username, password);

  await expect(page).toHaveURL(/\/books$/);
}

test.describe('Quản trị và thống kê (UI)', () => {

  // UI-13: Chỉnh sửa thông tin sách
  test('UI-13 Thủ thư sửa sách và lưu thay đổi', async ({ page }) => {

    const book = await createBook();
    const newTitle = `Sách đã sửa ${uid()}`;

    await loginAs(page, 'librarian', 'Lib@12345');

    const admin = new AdminPage(page);

    await admin.goto();
    await admin.tabBooks.click();
    await admin.searchBook(book.title);

    await expect(
      admin.bookRow(book.title)
    ).toBeVisible();

    await admin.editBook(book.id);

    await expect(admin.title)
      .toHaveValue(book.title);

    await admin.title.fill(newTitle);

    await admin.description.fill(
      'Mô tả mới của sách'
    );

    await admin.submit.click();

    await expect(admin.flash)
      .toContainText('Đã cập nhật thông tin sách');

    // Kiểm tra thông tin sau khi tải lại trang
    await admin.goto();

    await admin.tabBooks.click();
    await admin.searchBook(newTitle);

    await expect(
      admin.bookRow(newTitle)
    ).toBeVisible();

    await admin.editBook(book.id);

    await expect(admin.description)
      .toHaveValue('Mô tả mới của sách');
  });


  // UI-14: Hủy chỉnh sửa
  test('UI-14 Hủy chỉnh sửa, dữ liệu không đổi', async ({ page }) => {

    const book = await createBook();

    await loginAs(page, 'librarian', 'Lib@12345');

    const admin = new AdminPage(page);

    await admin.goto();
    await admin.tabBooks.click();
    await admin.searchBook(book.title);

    await expect(
      admin.bookRow(book.title)
    ).toBeVisible();

    await admin.editBook(book.id);

    await admin.title.fill(
      'Không lưu tên này'
    );

    await admin.cancel.click();

    await expect(admin.title)
      .toHaveValue('');

    // Kiểm tra dữ liệu gốc vẫn còn
    await admin.goto();
    await admin.tabBooks.click();
    await admin.searchBook(book.title);

    await expect(
      admin.bookRow(book.title)
    ).toBeVisible();
  });


  // UI-15: Thủ thư xác nhận trả sách
  test('UI-15 Thủ thư lọc và xác nhận trả sách', async ({ page }) => {

    const book = await createBook({
      copies: 1
    });

    const member = await createMember();

    await loginAs(
      page,
      member.username,
      member.password
    );

    const books = new BooksPage(page);

    await books.search(book.title);
    await books.borrow(book.title);

    await expect(books.flash)
      .toContainText('Mượn sách thành công');

    await books.logout();

    await expect(page)
      .toHaveURL(/\/login$/);

    // Đăng nhập thủ thư
    await loginAs(page, 'librarian', 'Lib@12345');

    const admin = new AdminPage(page);

    await admin.goto();
    await admin.tabLoans.click();

    await expect(admin.loanTable)
      .toBeVisible();

    await admin.loanSearch.fill(
      member.username
    );

    await admin.loanFilter.selectOption(
      'BORROWED'
    );

    await expect(
      admin.loanRow(book.title)
    ).toContainText('Đang mượn');

    await admin.returnLoan(book.title);

    await expect(admin.loanMessage)
      .toContainText('Đã xác nhận trả sách');

    await admin.loanFilter.selectOption(
      'RETURNED'
    );

    await expect(
      admin.loanRow(book.title)
    ).toContainText('Đã trả');

    // Kiểm tra số bản đã được hoàn lại
    await books.goto();
    await books.search(book.title);

    await expect(
      page.getByTestId(`stock-${book.id}`)
    ).toHaveText('1/1');
  });


  // UI-16: Kiểm tra dữ liệu Dashboard của Admin
  test('UI-16 Admin xem Dashboard với dữ liệu API', async ({ page }) => {

    await loginAs(page, 'admin', 'Admin@123');

    const dashboard = new DashboardPage(page);

    const [
      bookResponse,
      loanResponse,
      userResponse
    ] = await Promise.all([

      page.waitForResponse(res => {
        const url = new URL(res.url());

        return url.pathname === '/api/books'
          && url.searchParams.get('size') === '1';
      }),

      page.waitForResponse(res =>
        new URL(res.url()).pathname === '/api/loans'
      ),

      page.waitForResponse(res =>
        new URL(res.url()).pathname === '/api/users'
      ),

      dashboard.nav.click()
    ]);

    expect(bookResponse.ok()).toBeTruthy();
    expect(loanResponse.ok()).toBeTruthy();
    expect(userResponse.ok()).toBeTruthy();

    const [books, loans, users] = await Promise.all([
      bookResponse.json(),
      loanResponse.json(),
      userResponse.json()
    ]);

    const fmt = n => n.toLocaleString('vi-VN');

    await expect(dashboard.heading)
      .toBeVisible();

    await expect(
      dashboard.stat('Đầu sách')
    ).toHaveText(
      fmt(books.totalElements)
    );

    await expect(
      dashboard.stat('Tổng lượt mượn')
    ).toHaveText(
      fmt(loans.length)
    );

    await expect(
      dashboard.stat('Hội viên')
    ).toHaveText(
      fmt(users.filter(
        u => u.role === 'MEMBER'
      ).length)
    );

    await expect(dashboard.months)
      .toHaveCount(6);

    await expect(dashboard.refresh)
      .toBeEnabled();
  });


  // UI-17: Phân quyền Dashboard đối với thủ thư
  test('UI-17 Thủ thư xem thống kê nhưng không thấy số hội viên', async ({ page }) => {

    await loginAs(page, 'librarian', 'Lib@12345');

    const dashboard = new DashboardPage(page);

    await dashboard.nav.click();

    await expect(dashboard.heading)
      .toBeVisible();

    await expect(dashboard.stats)
      .toHaveCount(5);

    await expect(
      dashboard.stat('Hội viên')
    ).toHaveCount(0);

    await expect(dashboard.months)
      .toHaveCount(6);

    const admin = new AdminPage(page);

    await admin.goto();

    await expect(admin.tabUsers)
      .toHaveCount(0);

    await expect(admin.tabLoans)
      .toBeVisible();
  });


  // UI-18: Hội viên không được truy cập Dashboard
  test('UI-18 Hội viên không truy cập được Dashboard', async ({ page }) => {

    const member = await createMember();

    await loginAs(
      page,
      member.username,
      member.password
    );

    const dashboard = new DashboardPage(page);

    await expect(dashboard.nav)
      .toHaveCount(0);

    await dashboard.goto();

    await expect(page)
      .toHaveURL(/\/books$/);
  });


  // UI-19: Xem chi tiết sách
  test('UI-19 Xem chi tiết sách và đóng cửa sổ', async ({ page }) => {

    const book = await createBook();
    const member = await createMember();

    await loginAs(
      page,
      member.username,
      member.password
    );

    const books = new BooksPage(page);

    await books.search(book.title);
    await books.openDetail(book.title);

    await expect(books.detail)
      .toBeVisible();

    await expect(books.detail)
      .toContainText(book.title);

    await expect(books.detail)
      .toContainText('Tác giả UI');

    await books.closeDetail.click();

    await expect(books.detail)
      .toHaveCount(0);
  });

});