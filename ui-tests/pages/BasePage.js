class BasePage {
  constructor(page) {
    this.page = page;
    this.navBooks = page.getByTestId('nav-books');
    this.navLoans = page.getByTestId('nav-loans');
    this.navAdmin = page.getByTestId('nav-admin');
    this.userBadge = page.getByTestId('user-badge');
    this.logoutBtn = page.getByTestId('logout-btn');
    this.flash = page.getByTestId('flash');
  }
  async logout() {
    await this.logoutBtn.click();
  }
}
module.exports = { BasePage };
