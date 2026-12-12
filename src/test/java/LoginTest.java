// Playwright classes: Playwright, Browser, BrowserType, Page
import com.microsoft.playwright.*;
// @Test marks a method as a test that JUnit can run
import org.junit.jupiter.api.Test;
// assertTrue / assertEquals are the "expected result" checks
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {

    // Tells JUnit: "this method is a test, run it and report pass or fail"
    @Test
    void validLoginShowsProductsPage() {

        // Starts Playwright. The try(...) block closes everything
        // automatically when the test ends, even if it fails.
        try (Playwright playwright = Playwright.create()) {

            // Launches a Chromium (Chrome-like) browser.
            // setHeadless(false) = show the browser window so you can watch.
            // setSlowMo(500)     = wait 500 ms between actions so it is easy to follow.
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(500));

            // Opens a new, clean tab in that browser.
            // "page" is the object we use to control the website.
            Page page = browser.newPage();

            // STEP 1 of the manual test case: Open saucedemo.com
            page.navigate("https://www.saucedemo.com");

            // STEP 2: Enter username and password.
            // "#user-name" is a CSS selector: # means "the element with this id".
            // fill(...) clicks the field and types the text into it.
            page.fill("#user-name", "locked_out_user");
            page.fill("#password", "secret_sauce");

            // STEP 3: Click the Login button (the element with id "login-button")
            page.click("#login-button");

            // EXPECTED RESULT 1: the address in the browser now contains "inventory.html",
            // which is the Products page. If not, the test fails.
            assertTrue(page.url().contains("inventory.html"));

            // EXPECTED RESULT 2: the page heading says exactly "Products".
            // locator(".title") finds the element with class "title" (. means class).
            // textContent() reads the text inside it.
            // assertEquals(expected, actual) fails if the two values differ.
            assertEquals("Products", page.locator(".title").textContent());
        }
    }
    @Test
    void lockedOutUserSeesErrorMessage() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(500));
            Page page = browser.newPage();

            // Steps: open the site and try to log in as the locked-out user
            page.navigate("https://www.saucedemo.com");
            page.fill("#user-name", "locked_out_user");
            page.fill("#password", "secret_sauce");
            page.click("#login-button");

            // Expected result 1: we are NOT taken to the Products page
            assertFalse(page.url().contains("inventory.html"));

            // Expected result 2: an error message is shown and mentions "locked out"
            // [data-test="error"] is a CSS selector for an element with that attribute
            String error = page.locator("[data-test='error']").textContent();
            assertTrue(error.contains("locked out"));
        }
    }
    @Test
    void standardUserEntersWrongPassword() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(false));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();
            page.navigate("https://www.saucedemo.com/");
            page.locator("[data-test=\"username\"]").click();
            page.locator("[data-test=\"username\"]").fill("standard_user");
            page.locator("[data-test=\"password\"]").click();
            page.locator("[data-test=\"password\"]").fill("wrong_pass");
            page.locator("[data-test=\"login-button\"]").click();
            page.locator("[data-test=\"error\"]").click();
            assertThat(page.locator("[data-test=\"error\"]")).containsText("Epic sadface: Username and password do not match any user in this service");
        }
    }
}