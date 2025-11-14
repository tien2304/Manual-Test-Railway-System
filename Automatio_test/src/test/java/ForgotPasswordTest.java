import Common.Constant.Constant;
import PageObjects.RailWay.ForgotPasswordPage;
import PageObjects.RailWay.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class ForgotPasswordTest {
    private LoginPage loginPage;
    private ForgotPasswordPage forgotPasswordPage;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
        Constant.WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constant.LONG_TIMEOUT));
        Constant.WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));

        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        loginPage = new LoginPage();
        loginPage.open();
        forgotPasswordPage = loginPage.gotoForgotPasswordPage();
    }

    @Test(description = "TC12 - Errors display when password reset token is blank")
    public void TC12() {
        forgotPasswordPage.requestResetInstructions("vothituyetngan46@@gmail.com");
    }

    @Test(description = "TC13 - Errors display if password and confirm password don't match when resetting password")
    public void TC13() {
        forgotPasswordPage.requestResetInstructions("vothituyetngan46@gmail.com");
    }

    @AfterMethod
    public void tearDown() {
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }
    }
}