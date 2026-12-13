const { BasePage } = require('./BasePage');

class LoansPage extends BasePage {
  constructor(page) {
    super(page);
    this.rows = page.getByTestId('loan-row');
    this.empty = page.getByTestId('no-loans');
  }
  async goto() {
    await this.page.goto('/loans');
  }
  rowByTitle(title) {
    return this.rows.filter({ hasText: title });
  }
  async giveBack(title) {
    await this.rowByTitle(title).locator('[data-testid^="return-btn-"]').click();
  }
}
module.exports = { LoansPage };
