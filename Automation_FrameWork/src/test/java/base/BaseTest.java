package base;

import com.microsoft.playwright.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeMethod
    public void setUp(){
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setSlowMo(500)
        );
        context = browser.newContext(
                new Browser.NewContextOptions()
                        .setViewportSize(1280, 720)
        );
        page = context.newPage();
        page.setDefaultTimeout(30000); // 30 seconds — reasonable timeout
        page.setDefaultNavigationTimeout(60000); // 60 seconds for navigation
    }

    @AfterMethod
    public void tearDown(){
        if(page != null) page.close();
        if(context != null) context.close();
        if(browser != null) browser.close();
        if(playwright != null) playwright.close();
    }
}
