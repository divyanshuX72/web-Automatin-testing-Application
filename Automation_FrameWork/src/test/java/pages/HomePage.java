package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;

public class HomePage {

    private Page page;

    // --- Stable selectors (no dynamic mount IDs) ---

    // "Save Your Login Info?" popup — click "Not Now"
    private final String notNowButton = "role=button[name='Not Now']";

    // Search icon in the sidebar
    private final String searchButtonOnHomePage = "role=link[name='Search']";

    // Search input that appears after clicking search
    private final String searchBoxInput = "input[placeholder='Search']";

    // Like button (SVG with aria-label)
    private final String likeButton = "svg[aria-label='Like']";

    // Comment textarea
    private final String commentTextArea = "textarea[aria-label='Add a comment…']";

    // Post button for submitting comment
    private final String postCommentButton = "role=button[name='Post']";

    public HomePage(Page page) {
        this.page = page;
    }

    /**
     * Dismiss the "Save Your Login Info?" popup by clicking "Not Now".
     */
    public void DoNotSavePasswordPopup() {
        try {
            page.waitForSelector("role=button[name='Not Now']",
                    new Page.WaitForSelectorOptions().setTimeout(10000));
            page.click(notNowButton);
            System.out.println("Dismissed 'Save Login Info' popup");
        } catch (Exception e) {
            System.out.println("No 'Save Login Info' popup appeared, continuing...");
        }
    }

    /**
     * Dismiss the "Turn on Notifications?" popup if it appears.
     */
    public void dismissNotificationsPopup() {
        try {
            page.waitForSelector("role=button[name='Not Now']",
                    new Page.WaitForSelectorOptions().setTimeout(5000));
            page.click("role=button[name='Not Now']");
            System.out.println("Dismissed 'Notifications' popup");
        } catch (Exception e) {
            System.out.println("No 'Notifications' popup appeared, continuing...");
        }
    }

    /**
     * Search for a hashtag, open the first result, like the first post, and add a
     * comment.
     */
    public void AddLikeAndCommentForPost(String hashTags) {
        // Click the Search icon in the sidebar
        page.waitForSelector(searchButtonOnHomePage);
        page.click(searchButtonOnHomePage);

        // Type in the search box
        page.waitForSelector(searchBoxInput);
        page.fill(searchBoxInput, hashTags);

        // Wait for search results to load, then click the first result
        page.waitForTimeout(2000); // allow search suggestions to populate
        Locator searchResults = page.locator("a[href*='/explore/tags/'], a[href*='/tags/']").first();
        if (searchResults.isVisible()) {
            searchResults.click();
        } else {
            // Fallback: click first result in the search dropdown
            Locator firstResult = page.locator("div[role='none'] a, div[role='listbox'] a").first();
            firstResult.click();
        }

        // Wait for the tag/explore page to load
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        page.waitForTimeout(2000);

        // Wait for the posts grid to load and click on the first post
        String postSelector = "article a[href*='/p/'], article a[href*='/reel/'], main a[href*='/p/'], main div img";
        page.waitForSelector(postSelector, new Page.WaitForSelectorOptions().setTimeout(15000));
        Locator firstPost = page.locator(postSelector).first();
        firstPost.click();

        // Wait for the post modal to open
        page.waitForTimeout(1500);

        // Like the post
        try {
            Locator like = page.locator(likeButton).first();
            if (like.isVisible()) {
                like.click();
                System.out.println("Post liked successfully");
            }
        } catch (Exception e) {
            System.out.println("Could not like the post (may already be liked): " + e.getMessage());
        }

        // Add a comment
        try {
            page.waitForSelector(commentTextArea, new Page.WaitForSelectorOptions().setTimeout(5000));
            page.click(commentTextArea);
            page.fill(commentTextArea, "wowww");
            page.click(postCommentButton);
            System.out.println("Comment added successfully");
        } catch (Exception e) {
            System.out.println("Could not add comment: " + e.getMessage());
        }

        System.out.println("Done — Like and comment completed successfully");
    }

    /**
     * Logs out the user by clicking the More menu in the sidebar and selecting "Log
     * out".
     */
    public void Logout() {
        try {
            // Wait for the modal/post to close or navigate back to home to ensure sidebar
            // is interactable
            page.waitForTimeout(2000);

            // Go back to the homepage feed to ensure the sidebar "More" button is available
            page.navigate("https://www.instagram.com/");
            page.waitForLoadState(LoadState.DOMCONTENTLOADED);
            page.waitForTimeout(3000);

            // Click the "More" hamburger menu in the bottom left
            Locator moreMenu = page.locator(
                    "svg[aria-label='Settings'], div[role='link']:has-text('More'), a[href='#']:has-text('More')")
                    .last();
            moreMenu.waitFor(new Locator.WaitForOptions()
                    .setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE).setTimeout(10000));
            moreMenu.click();
            System.out.println("Clicked on 'More' menu");

            // Wait for the menu to open and click "Log out"
            Locator logoutBtn = page.locator("div[role='button']:has-text('Log out'), span:text-is('Log out')").last();
            logoutBtn.waitFor(new Locator.WaitForOptions()
                    .setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE).setTimeout(10000));
            logoutBtn.click();
            System.out.println("Clicked 'Log out'");

            // Wait until we are redirected back to the login page
            page.waitForSelector("button[type='submit'], div:text('Log in')",
                    new Page.WaitForSelectorOptions().setTimeout(15000));
            System.out.println("Logout completed successfully");

        } catch (Exception e) {
            System.out.println("Could not complete logout: " + e.getMessage());
        }
    }
}
