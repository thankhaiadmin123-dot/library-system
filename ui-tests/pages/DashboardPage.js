const { BasePage } = require('./BasePage');

class DashboardPage extends BasePage {
  constructor(page) {
    super(page);

    this.nav = page.getByTestId('nav-dashboard');

    this.heading = page.getByRole('heading', {
      name: 'Thống kê thư viện'
    });

    this.stats = page.locator(
      '.dashboard-stats .dashboard-stat'
    );

    this.months = page.locator('.dashboard-month');

    this.ranking = page.locator(
      '.dashboard-ranking'
    );

    this.refresh = page.getByRole('button', {
      name: 'Làm mới'
    });
  }

  stat(label) {
    return this.stats.filter({
      has: this.page.getByText(label, {
        exact: true
      })
    }).locator('strong');
  }

  async goto() {
    await this.page.goto('/dashboard');
  }
}

module.exports = { DashboardPage };