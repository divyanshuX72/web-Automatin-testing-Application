package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;

public class LoginPage {

    private Page page;

    // Stable selectors using fallback selectors for robustness
    private final String usernameInput = "input[name='username'], input[aria-label*='username' i], input[type='text']";
    private final String passwordInput = "input[name='password'], input[aria-label*='password' i], input[type='password']";
    private final String loginButton = "button:has-text('Log in'), div[role='button']:has-text('Log in'), button[type='submit']";

    public LoginPage(Page page) {
        this.page = page;
    }

    public void LoginMethod(String username, String password) {
        // Wait for the login form to fully load, but remove NETWORKIDLE to avoid
        // timeout
        page.waitForSelector(usernameInput, new Page.WaitForSelectorOptions().setTimeout(25000));

        // Click and fill username using simulated keystrokes
        Locator usernameField = page.locator(usernameInput).first();
        usernameField.click();
        usernameField.pressSequentially(username, new Locator.PressSequentiallyOptions().setDelay(100));

        // Click and fill password using simulated keystrokes
        Locator passwordField = page.locator(passwordInput).first();
        passwordField.click();
        passwordField.pressSequentially(password, new Locator.PressSequentiallyOptions().setDelay(100));

        // Let React state update and enable the login button
        page.waitForTimeout(500);

        // Click login button (Wait until it is strictly visible and clickable)
        Locator btn = page.locator(loginButton).first();
        btn.waitFor(
                new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE));
        btn.click();

        // Wait for navigation after login
        page.waitForLoadState(LoadState.NETWORKIDLE);
        System.out.println("Login Completed");
    }
}
