import Common.Constant.Constant;
import DataObjects.User;
import PageObjects.RailWay.ChangePasswordPage;
import PageObjects.RailWay.HomePage;
import PageObjects.RailWay.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class ChangePasswordTest {
    private HomePage homePage;
    private LoginPage loginPage;
    private ChangePasswordPage changePasswordPage;
    private User validUser;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
        Constant.WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constant.LONG_TIMEOUT));
        Constant.WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        homePage = new HomePage();
        loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        changePasswordPage = homePage.gotoChangePassword();
    }

    @Test(description = "TC09 - User can change password")
    public void TC09() {
        changePasswordPage.changePassword("1123456789", "abc123456", "abc123456");
        String expectedMsg = "Your password has been updated!";
        Assert.assertEquals(changePasswordPage.getSuccessMessage(), expectedMsg);
    }

    @AfterMethod
    public void tearDown() {
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }
    }
}