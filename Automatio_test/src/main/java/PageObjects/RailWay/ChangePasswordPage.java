package PageObjects.RailWay;

import Common.Constant.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ChangePasswordPage {

    private final By txtCurrentPassword = By.xpath("//input[@id='currentPassword']");
    private final By txtNewPassword = By.xpath("//input[@id='newPassword']");
    private final By txtConfirmPassword = By.xpath("//input[@id='confirmPassword']");
    private final By btnChangePassword = By.xpath("//input[@type='submit']");
    private final By successMessage = By.xpath("//p[@class='message success']");

    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        WebElement currentPasswordField = Constant.WEBDRIVER.findElement(txtCurrentPassword);
        WebElement newPasswordField = Constant.WEBDRIVER.findElement(txtNewPassword);
        WebElement confirmPasswordField = Constant.WEBDRIVER.findElement(txtConfirmPassword);
        WebElement changeButton = Constant.WEBDRIVER.findElement(btnChangePassword);

        currentPasswordField.clear();
        currentPasswordField.sendKeys(currentPassword);
        newPasswordField.clear();
        newPasswordField.sendKeys(newPassword);
        confirmPasswordField.clear();
        confirmPasswordField.sendKeys(confirmPassword);
        changeButton.click();

        new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT))
                .until(ExpectedConditions.visibilityOfElementLocated(successMessage));
    }

    public String getSuccessMessage() {
        return Constant.WEBDRIVER.findElement(successMessage).getText();
    }
}