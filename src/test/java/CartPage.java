import com.microsoft.playwright.Page;

public class CartPage {

    private final Page page;

    public CartPage(Page page) {
        this.page = page;
    }
    public void open() {
        page.navigate("https://www.saucedemo.com/cart.html");
    }

    public int countProductsInCart() {
        return page.locator("[data-test='shopping-cart-badge']").count();
    }

    public boolean isCartOpen() {
        return page.url().contains("cart.html");
    }




}
