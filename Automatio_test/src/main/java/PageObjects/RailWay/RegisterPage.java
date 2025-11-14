package PageObjects.RailWay;

import Common.Constant.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {

    private final By txtEmail           = By.xpath("//input[@id='email']");
    private final By txtPassword        = By.xpath("//input[@id='password']");
    private final By txtConfirmPassword = By.xpath("//input[@id='confirmPassword']");
    private final By txtPid             = By.xpath("//input[@id='pid']");
    private final By btnRegister        = By.xpath("//input[@type='submit']");

    private final By errorMessage       = By.cssSelector(Constant.REGISTER_ERROR_MESSAGE);
    private final By errorPasswordLabel = By.xpath("//label[@for='password' and contains(@class,'validation-error')]");
    private final By errorPidLabel      = By.xpath("//label[@for='pid' and contains(@class,'validation-error')]");
    private final By successMessage     = By.xpath("//div[@id='content']/p");

    public void register(String email, String password, String confirmPassword, String pid) {
        WebElement emailField           = Constant.WEBDRIVER.findElement(txtEmail);
        WebElement passwordField        = Constant.WEBDRIVER.findElement(txtPassword);
        WebElement confirmPasswordField = Constant.WEBDRIVER.findElement(txtConfirmPassword);
        WebElement pidField             = Constant.WEBDRIVER.findElement(txtPid);
        WebElement registerButton       = Constant.WEBDRIVER.findElement(btnRegister);

        emailField.clear();
        emailField.sendKeys(email);
        passwordField.clear();
        passwordField.sendKeys(password);
        confirmPasswordField.clear();
        confirmPasswordField.sendKeys(confirmPassword);
        pidField.clear();
        pidField.sendKeys(pid);
        registerButton.click();

    }

    public String getErrorMessage() {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage));
        return Constant.WEBDRIVER.findElement(errorMessage).getText().trim();
    }

    public String getErrorPasswordMessage() {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(errorPasswordLabel));
        return Constant.WEBDRIVER.findElement(errorPasswordLabel).getText().trim();
    }

    public String getPidErrorMessage() {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(errorPidLabel));
        return Constant.WEBDRIVER.findElement(errorPidLabel).getText().trim();
    }

    public String getSuccessMessage() {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage));
        return Constant.WEBDRIVER.findElement(successMessage).getText().trim();
    }
}