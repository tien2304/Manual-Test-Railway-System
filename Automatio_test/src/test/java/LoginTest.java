import Common.Constant.Constant;
import DataObjects.User;
import PageObjects.RailWay.HomePage;
import PageObjects.RailWay.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

import static Common.Constant.Constant.WEBDRIVER;

public class LoginTest {
    private HomePage homePage;
    private LoginPage loginPage;
    private User validUser;
    private User unactivatedUser;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        WEBDRIVER = new ChromeDriver();
        WEBDRIVER.manage().window().maximize();
        WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constant.LONG_TIMEOUT));
        WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));

        WEBDRIVER.get(Constant.RAILWAY_URL);
        homePage = new HomePage();
        loginPage = homePage.gotoLoginPage();
        unactivatedUser = new User("linh@gmail.com", "12345");
    }
    @Test(description = "TC01 - User can log into Railway with valid username and password")
    public void TC01() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        WebDriverWait wait = new WebDriverWait(WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        String contentText = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(Constant.CONTENT_ELEMENT))).getText();
        Assert.assertTrue(contentText.contains("Welcome"), "Welcome message not displayed");
    }

    @Test(description = "TC02 - User can't login with blank 'Username' textbox")
    public void TC02() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login("", Constant.PASSWORD);
        String expectedMsg = "There was a problem with your login and/or errors exist in your form.";
        String actualMsg = loginPage.getErrorMessage();
        Assert.assertEquals(actualMsg,expectedMsg);

    }

    @Test(description = "TC03 - User cannot log into Railway with invalid password")
    public void TC03() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, "");
        String expectedMsg = "There was a problem with your login and/or errors exist in your form.";
        String actualMsg = loginPage.getErrorMessage();
        Assert.assertEquals(actualMsg,expectedMsg); }

    @Test(description = "TC04 - Login page displays when un-logged User clicks on 'Book ticket' tab")
    public void TC04() {
        homePage.open();
        homePage.gotoBookTicketPage();
        LoginPage loginPage= new LoginPage();
        String currentUrl = WEBDRIVER.getCurrentUrl();
        String pageTitle = WEBDRIVER.getTitle();
        Assert.assertTrue(currentUrl.contains("Login"), "Login page not displayed");
    }

    @Test(description = "TC05 - System shows message when user enters wrong password several times")
    public void TC05() {
        for (int i = 1; i <= 4; i++) {
            System.out.println("Login attempt " + i + " with wrong password");
            loginPage.login(Constant.USERNAME, "");
            new WebDriverWait(WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(Constant.ERROR_MESSAGE)));
        }
        String expectedMsg = "You have used 4 out of 5 login attempts. After all 5 have been used, you will be unable to login for 15 minutes.";
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMsg);
    }

    @Test(description = "TC06 - Additional pages display once user logged in")
    public void TC06() {
        System.out.println("TC06 - Additional pages display once user logged in");
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        WebDriverWait wait = new WebDriverWait(WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='menu']//a[@href='/Page/ManageTicket.cshtml']"))).isDisplayed(), "My ticket tab not displayed");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='menu']//a[@href='/Account/ChangePassword.cshtml']"))).isDisplayed(), "Change password tab not displayed");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='menu']//a[@href='/Account/Logout']"))).isDisplayed(), "Logout tab not displayed");

        WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Page/ManageTicket.cshtml']")).click();
        wait.until(ExpectedConditions.urlContains("/Page/ManageTicket.cshtml"));
        Assert.assertTrue(WEBDRIVER.getCurrentUrl().contains("/Page/ManageTicket.cshtml"), "Not redirected to My Ticket page");

        homePage.open();
        WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Account/ChangePassword.cshtml']")).click();
        wait.until(ExpectedConditions.urlContains("/Account/ChangePassword.cshtml"));
        Assert.assertTrue(WEBDRIVER.getCurrentUrl().contains("/Account/ChangePassword.cshtml"), "Not redirected to Change Password page");
    }

    @Test(description = "TC08 - User can't login with an account hasn't been activated")
    public void TC08() {
        System.out.println("TC08 - User can't login with an account hasn't been activated");
        loginPage.login(unactivatedUser.getUsername(), unactivatedUser.getPassword());
        String expectedMsg = "Invalid username or password. Please try again.";
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMsg);
    }




    @AfterMethod
    public void tearDown() {
        if (WEBDRIVER != null) {
            WEBDRIVER.quit();
        }
    }
}