const { expect } = require('@playwright/test');
const { BasePage } = require('./BasePage');

class BooksPage extends BasePage {
  constructor(page) {
    super(page);

    this.searchInput = page.getByTestId('search-input');
    this.searchBtn = page.getByTestId('search-btn');

    this.rows = page.getByTestId('book-row');
    this.noResult = page.getByTestId('no-result');

    this.detail = page.getByTestId('book-detail');
    this.closeDetail = page.getByTestId('detail-close');
  }

  async goto() {
    await this.page.goto('/books');
  }

  async search(keyword) {
    await this.searchInput.fill(keyword);

    const [response] = await Promise.all([
      this.page.waitForResponse(res => {
        const url = new URL(res.url());

        return res.request().method() === 'GET'
          && url.pathname === '/api/books'
          && url.searchParams.get('keyword') === keyword;
      }),

      this.searchBtn.click()
    ]);

    expect(response.ok()).toBeTruthy();

    const data = await response.json();

    await expect(this.rows)
      .toHaveCount(data.content.length);
  }

  rowByTitle(title) {
    return this.rows.filter({
      hasText: title
    });
  }

  async borrow(title) {
    await this.rowByTitle(title)
      .locator('[data-testid^="borrow-btn-"]')
      .click();
  }

  async openDetail(title) {
    await this.rowByTitle(title)
      .getByRole('button', {
        name: title,
        exact: true
      })
      .click();
  }
}

module.exports = { BooksPage };