import com.microsoft.playwright.Page;

public class ProductsPage {

    private final Page page;

    public ProductsPage(Page page) {
        this.page = page;
    }

    // Read the page heading ("Products")
    public String title() {
        return page.locator(".title").textContent();
    }

    // Check that we are on the Products page
    public boolean isOpen() {
        return page.url().contains("inventory.html");
    }

    // Count how many products are listed
    public int productCount() {
        return page.locator(".inventory_item").count();
    }
}