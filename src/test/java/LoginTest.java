import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {

    // Shared by all tests in this class: one Playwright, one browser
    static Playwright playwright;
    static Browser browser;

    // Created fresh for every test, so tests don't affect each other
    BrowserContext context;
    Page page;
    LoginPage loginPage;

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
        loginPage = new LoginPage(page);
        loginPage.open();
    }

    @AfterEach  // runs after EACH test: close that profile
    void closeContext() {
        context.close();
    }

    @Test
    void validLoginShowsProductsPage() {
        loginPage.loginAs("standard_user", "secret_sauce");

        ProductsPage productPage = new ProductsPage(page);
        assertTrue(productPage.isOpen());
        assertEquals("Products" , productPage.title());
    }

    @Test
    void lockedOutUserSeesErrorMessage() {
        loginPage.loginAs("locked_out_user","secret_sauce");

        assertFalse(page.url().contains("inventory.html"));
        assertTrue(page.locator("[data-test='error']").textContent().contains("locked out"));
    }

    @Test
    void wrongPasswordShowsError() {
        loginPage.loginAs("standard_user","wrong_password");

        assertThat(page.locator("[data-test=\"error\"]"))
                .containsText("do not match any user");
    }

    @Test
    void productsPageListsSixProducts() {
        loginPage.loginAs("standard_user", "secret_sauce");
        ProductsPage productPage = new ProductsPage(page);

        assertEquals(6, productPage.productCount());
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/expected-product-images.csv",
                   numLinesToSkip = 1)
    void printProductImagePaths(String expectedAlt, String expectedSrc) {
        loginPage.loginAs("standard_user", "secret_sauce");
        ProductsPage productPage = new ProductsPage(page);

        String actualSrc = productPage.productImagePaths().get(expectedAlt);
        assertEquals(expectedSrc, actualSrc);
        assertEquals(6, productPage.productImagePaths().size());
    }

    @ParameterizedTest(name = "{0} can log in")
    @ValueSource(strings = {
            "standard_user", "problem_user", "performance_glitch_user",
            "error_user", "visual_user"
    })
    void usersWhoCanLogInReachTheProductsPage(String username) {
        loginPage.loginAs(username, "secret_sauce");

        assertThat(page).hasURL(Pattern.compile(".*inventory\\.html"));
    }

    @ParameterizedTest(name = "{0} gets error: {2}")
    @CsvSource({
            "locked_out_user, secret_sauce, locked out",
            "standard_user, wrong_pass, do not match any user",
            "unknown_user, secret_sauce, do not match any user"
    })
    void blockedLoginsShowAnError(String username, String password, String expectedErrorPart) {
        loginPage.loginAs(username, password);

        assertTrue(loginPage.errorMessage().contains(expectedErrorPart));
    }
}