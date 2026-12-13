const { BasePage } = require('./BasePage');

class AdminPage extends BasePage {
  constructor(page) {
    super(page);

    this.tabUsers = page.getByTestId('tab-users');
    this.tabBooks = page.getByTestId('tab-books');
    this.tabLoans = page.getByTestId('tab-loans');

    this.userRows = page.getByTestId('user-row');
    this.bookRows = page.getByTestId('admin-book-row');

    this.isbn = page.getByTestId('bk-isbn');
    this.title = page.getByTestId('bk-title');
    this.author = page.getByTestId('bk-author');
    this.category = page.getByTestId('bk-category');
    this.copies = page.getByTestId('bk-copies');
    this.description = page.getByTestId('bk-desc');

    this.submit = page.getByTestId('bk-submit');
    this.cancel = page.getByTestId('bk-cancel');

    this.searchInput = page.getByTestId('admin-search');
    this.searchBtn = page.getByTestId('admin-search-btn');

    this.loanSearch = page.getByLabel('Tìm phiếu mượn');
    this.loanFilter = page.getByLabel('Lọc trạng thái');

    this.loanTable = page.locator('.loan-table');

    this.loanMessage = page.locator(
      '.loan-management .msg'
    );
  }

  async goto() {
    await this.page.goto('/admin');
  }

  async addBook({ isbn, title, author, category, copies }) {
    await this.isbn.fill(isbn);
    await this.title.fill(title);
    await this.author.fill(author);
    await this.category.fill(category);
    await this.copies.fill(String(copies));

    await this.submit.click();
  }

  async searchBook(keyword) {
    await this.searchInput.fill(keyword);
    await this.searchBtn.click();
  }

  bookRow(title) {
    return this.bookRows.filter({
      has: this.page.getByText(title, { exact: true })
    });
  }

  async editBook(id) {
    await this.page.getByTestId(`edit-btn-${id}`).click();
  }

  loanRow(title) {
    return this.loanTable.locator('tbody tr')
      .filter({
        has: this.page.getByText(title, {
          exact: true
        })
      });
  }

  async returnLoan(title) {
    this.page.once(
      'dialog',
      dialog => dialog.accept()
    );

    await this.loanRow(title)
      .getByRole('button', {
        name: 'Xác nhận trả'
      })
      .click();
  }
}

module.exports = { AdminPage };