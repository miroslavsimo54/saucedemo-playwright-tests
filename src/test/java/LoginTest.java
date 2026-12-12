import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {

    // Shared by all tests in this class: one Playwright, one browser
    static Playwright playwright;
    static Browser browser;

    // Created fresh for every test, so tests don't affect each other
    BrowserContext context;
    Page page;

    @BeforeAll  // runs once, before the first test
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(300));
    }

    @AfterAll  // runs once, after the last test
    static void closeBrowser() {
        browser.close();
        playwright.close();
    }

    @BeforeEach  // runs before EACH test: clean browser profile, login page open
    void openLoginPage() {
        context = browser.newContext();
        page = context.newPage();
        page.navigate("https://www.saucedemo.com/");
    }

    @AfterEach  // runs after EACH test: close that profile
    void closeContext() {
        context.close();
    }

    @Test
    void validLoginShowsProductsPage() {
        page.fill("#user-name", "standard_user");
        page.fill("#password", "secret_sauce");
        page.click("#login-button");

        assertTrue(page.url().contains("inventory.html"));
        assertEquals("Products", page.locator(".title").textContent());
    }

    @Test
    void lockedOutUserSeesErrorMessage() {
        page.fill("#user-name", "locked_out_user");
        page.fill("#password", "secret_sauce");
        page.click("#login-button");

        assertFalse(page.url().contains("inventory.html"));
        assertTrue(page.locator("[data-test='error']").textContent().contains("locked out"));
    }

    @Test
    void wrongPasswordShowsError() {
        page.locator("[data-test=\"username\"]").fill("standard_user");
        page.locator("[data-test=\"password\"]").fill("wrong_pass");
        page.locator("[data-test=\"login-button\"]").click();

        assertThat(page.locator("[data-test=\"error\"]"))
                .containsText("do not match any user");
    }
}