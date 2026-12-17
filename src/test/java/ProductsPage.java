import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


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

    //nth index
    public Map<String, String> productImagePaths () {
        HashMap<String, String> imagePaths = new HashMap<>();
        Locator images = page.locator("img.inventory_item_img");
        int x = images.count();
        for (int i = 0; i < x; i++) {
            imagePaths.put
                    (images.nth(i).getAttribute("alt"),
                    images.nth(i).getAttribute("src"));
        }
        return imagePaths;
        }

    }