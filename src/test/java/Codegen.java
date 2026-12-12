import com.microsoft.playwright.CLI;

public class Codegen {
    public static void main(String[] args) throws Exception {
        // Starts Playwright's code generator on the given website
        CLI.main(new String[]{"codegen", "https://www.saucedemo.com"});
    }
}