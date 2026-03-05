package tests;

import base.BaseTest;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;

import com.microsoft.playwright.options.LoadState;
import java.util.Random;

public class TestCases extends BaseTest {

    @Test
    public void TC01_userInterfaceValidation() {
        LoginPage loginPage = new LoginPage(page);
        HomePage homePage = new HomePage(page);
        Random rand = new Random(); // Fixed: was never initialized before

        String[] hashTags = { "#Flower", "#Marvel", "#Cars", "#Meme", "#Image" };

        // Navigate to Instagram and wait for DOM completely
        page.navigate("https://www.instagram.com/");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        // Login
        loginPage.LoginMethod("media@eklay.in", "9w$/3kQ~");

        // Handle post-login popups
        homePage.DoNotSavePasswordPopup();
        homePage.dismissNotificationsPopup();

        // Pick a random hashtag and interact with a post
        int i = rand.nextInt(hashTags.length); // use .length instead of hardcoded 4
        System.out.println("Selected hashtag: " + hashTags[i]);
        homePage.AddLikeAndCommentForPost(hashTags[i]);

        // Complete the flow by logging out
        System.out.println("Initiating logout flow...");
        homePage.Logout();
    }
}
