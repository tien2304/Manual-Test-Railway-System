package PageObjects.RailWay;

import Common.Constant.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ForgotPasswordPage {

    private final By txtEmail = By.xpath("//input[@id='email']");
    private final By btnSendInstructions = By.xpath("//input[@value='Send Instructions']");
    private final By txtNewPassword = By.xpath("//input[@id='newPassword']");
    private final By txtConfirmPassword = By.xpath("//input[@id='confirmPassword']");
    private final By txtResetToken = By.xpath("//input[@id='token']");
    private final By btnResetPassword = By.xpath("//input[@value='Reset Password']");
    private final By mainErrorMessage = By.cssSelector("p.message.error");
    private final By tokenErrorMessage = By.xpath("//label[@for='token']//following-sibling::span");
    private final By confirmPasswordErrorMessage = By.xpath("//label[@for='confirmPassword']//following-sibling::span");

    public void requestResetInstructions(String email) {
        WebElement emailField = Constant.WEBDRIVER.findElement(txtEmail);
        WebElement sendButton = Constant.WEBDRIVER.findElement(btnSendInstructions);

        emailField.clear();
        emailField.sendKeys(email);
        sendButton.click();
    }

    public void resetPassword(String newPassword, String confirmPassword, String resetToken) {
        WebElement newPasswordField = Constant.WEBDRIVER.findElement(txtNewPassword);
        WebElement confirmPasswordField = Constant.WEBDRIVER.findElement(txtConfirmPassword);
        WebElement resetTokenField = Constant.WEBDRIVER.findElement(txtResetToken);
        WebElement resetButton = Constant.WEBDRIVER.findElement(btnResetPassword);

        newPasswordField.clear();
        newPasswordField.sendKeys(newPassword);
        confirmPasswordField.clear();
        confirmPasswordField.sendKeys(confirmPassword);
        resetTokenField.clear();
        resetTokenField.sendKeys(resetToken);
        resetButton.click();

        new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT))
                .until(ExpectedConditions.visibilityOfElementLocated(mainErrorMessage));
    }

    public String getMainErrorMessage() {
        return Constant.WEBDRIVER.findElement(mainErrorMessage).getText();
    }

    public String getTokenErrorMessage() {
        return Constant.WEBDRIVER.findElement(tokenErrorMessage).getText();
    }

    public String getConfirmPasswordErrorMessage() {
        return Constant.WEBDRIVER.findElement(confirmPasswordErrorMessage).getText();
    }
}