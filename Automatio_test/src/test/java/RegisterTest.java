import Common.Common.Utilities;
import Common.Constant.Constant;
import PageObjects.RailWay.HomePage;
import PageObjects.RailWay.RegisterPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class RegisterTest {
    private HomePage homePage;
    private RegisterPage registerPage;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
        Constant.WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constant.LONG_TIMEOUT));
        Constant.WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        homePage = new HomePage();
        registerPage = homePage.gotoRegisterPage();
    }

    @Test(description = "TC07 - User can create new account")
    public void TC07() {
        String randomEmail = Utilities.generateRandomEmail();
        String password = "Test@1234";
        String pid = "123456789";
        registerPage.register(randomEmail, password, password, pid);
        String expectedMsg = "Thank you for registering your account";
        String actualMsg = registerPage.getSuccessMessage();
        Assert.assertEquals(actualMsg.trim(), expectedMsg, "Success message not displayed correctly.");
    }

    @Test(description = "TC10 - User can't create account with 'Confirm password' not matching 'Password'")
    public void TC10() {
        registerPage.register("tlinh12345@gmail.com", "123456789", "987654321", "1234567889");
        String expectedMsg = "There're errors in the form. Please correct the errors and try again.";
        String actualMsg = registerPage.getErrorMessage();
        Assert.assertEquals(actualMsg.trim(), expectedMsg, "Error message not displayed correctly for mismatched password.");
    }

    @Test(description = "TC11 - User can't create account while password and PID fields are empty")
    public void TC11() {
        registerPage.register("tlinh12345@gmail.com", "", "", "");
        String expectedFormMsg = "There're errors in the form. Please correct the errors and try again.";
        Assert.assertEquals(registerPage.getErrorMessage().trim(), expectedFormMsg, "General error message not correct.");
        String expectedPasswordError = "Invalid password length";
        Assert.assertEquals(registerPage.getErrorPasswordMessage().trim(), expectedPasswordError, "Password error message not correct.");
        String expectedPidError = "Invalid ID length";
        Assert.assertEquals(registerPage.getPidErrorMessage().trim(), expectedPidError, "PID error message not correct.");
    }

    @AfterMethod
    public void tearDown() {
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }
    }
}