package PageObjects.RailWay;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import Common.Constant.Constant;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final By txtUsername = By.xpath("//input[@id='username']");
    private final By txtPassword = By.xpath("//input[@id='password']");
    private final By btnLogin = By.xpath("//input[@type='submit' and @value='login']");
    private final By lblErrorMessage = By.xpath("//p[contains(@class, 'message') and contains(@class, 'error')]");
    private WebElement getTxtUsername() {
        return Constant.WEBDRIVER.findElement(txtUsername);
    }
    private WebElement getTxtPassword() {
        return Constant.WEBDRIVER.findElement(txtPassword);
    }
    private WebElement getBtnLogin() {
        return Constant.WEBDRIVER.findElement(btnLogin);
    }
    private WebElement getLblErrorMessage() {
        return Constant.WEBDRIVER.findElement(lblErrorMessage);
    }



    public void login(String username, String password) {
        getTxtUsername().sendKeys(username);
        getTxtPassword().sendKeys(password);

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(getBtnLogin()));

        JavascriptExecutor js = (JavascriptExecutor) Constant.WEBDRIVER;
        js.executeScript("arguments[0].click();", getBtnLogin());
    }
    public String getErrorMessage() {
        WebElement errorMsg = Constant.WEBDRIVER.findElement(By.cssSelector("p.message.error.LoginForm"));
        return errorMsg.getText().trim();

    }
    public void open() {
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        HomePage homePage = new HomePage();
        LoginPage loginPage = homePage.gotoLoginPage();
    }

    public ForgotPasswordPage gotoForgotPasswordPage() {
        Constant.WEBDRIVER.findElement(By.xpath("//a[contains(text(), 'Forgot Password')]")).click();
        return new ForgotPasswordPage();
    }
}