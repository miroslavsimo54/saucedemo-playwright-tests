import com.microsoft.playwright.Page;

public class LoginPage {

    // The browser tab this page object controls
    private final Page page;

    // Runs when you write: new LoginPage(page)
    public LoginPage(Page page) {
        this.page = page;
    }

    // Action: open the login page
    public void open() {
        page.navigate("https://www.saucedemo.com/");
    }

    // Action: fill in the form and click Login
    public void loginAs(String username, String password) {
        page.locator("[data-test='username']").fill(username);
        page.locator("[data-test='password']").fill(password);
        page.locator("[data-test='login-button']").click();
    }

    // Read the error message shown on the page
    public String errorMessage() {
        return page.locator("[data-test='error']").textContent();
    }
}