const { BasePage } = require('./BasePage');

class LoginPage extends BasePage {
  constructor(page) {
    super(page);
    this.username = page.getByTestId('username');
    this.password = page.getByTestId('password');
    this.fullName = page.getByTestId('fullName');
    this.email = page.getByTestId('email');
    this.loginBtn = page.getByTestId('login-btn');
    this.registerBtn = page.getByTestId('register-btn');
    this.toggle = page.getByTestId('toggle-mode');
    this.error = page.getByTestId('error-msg');
  }
  async goto() {
    await this.page.goto('/login');
  }
  async login(username, password) {
    await this.username.fill(username);
    await this.password.fill(password);
    await this.loginBtn.click();
  }
  async register({ username, password, fullName, email }) {
    await this.toggle.click();
    await this.username.fill(username);
    await this.fullName.fill(fullName);
    await this.email.fill(email);
    await this.password.fill(password);
    await this.registerBtn.click();
  }
}
module.exports = { LoginPage };
