package PageObjects.RailWay;

import Common.Constant.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TimetablePage {
    private final String dynamicBookTicketLink = "//tr[td[2][text()='%s'] and td[3][text()='%s']]//a[contains(@href,'BookTicketPage') and contains(@href,'id1=5&id2=1')]";
    private final By overlay = By.xpath("//div[contains(@style,'width: 100%') and contains(@style,'color: White')]"); // XPath cho div che phủ

    public WebElement getBookTicketLink(String departStation, String arriveStation) {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//tr[@class='TableSmallHeader']")));
        String xpath = String.format(dynamicBookTicketLink, departStation, arriveStation);
        Constant.logInfo("Tìm liên kết Book ticket với XPath: " + xpath);
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        } catch (Exception e) {
            Constant.logError("Không tìm thấy liên kết Book ticket cho " + departStation + " -> " + arriveStation);
            throw new RuntimeException("Không tìm thấy liên kết Book ticket: " + e.getMessage());
        }
    }

    public BookTicketPage clickBookTicketLink() {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        WebElement link = getBookTicketLink("Huế", "Sài Gòn");
        Constant.logInfo("Nhấp liên kết Book ticket cho Huế -> Sài Gòn");

        try {
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(overlay));
                Constant.logInfo("Overlay đã biến mất hoặc không tồn tại");
            } catch (Exception e) {
                Constant.logInfo("Không có overlay hoặc không thể chờ overlay biến mất: " + e.getMessage());
            }

            ((JavascriptExecutor) Constant.WEBDRIVER).executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", link);
            Constant.logInfo("Đã cuộn trang đến liên kết Book ticket");

            wait.until(ExpectedConditions.elementToBeClickable(link));

            try {
                link.click();
                Constant.logInfo("Đã nhấp liên kết Book ticket bằng hành động thông thường");
            } catch (Exception e) {
                Constant.logInfo("Nhấp thông thường thất bại, thử nhấp bằng JavaScript: " + e.getMessage());
                ((JavascriptExecutor) Constant.WEBDRIVER).executeScript("arguments[0].click();", link);
                Constant.logInfo("Đã nhấp liên kết Book ticket bằng JavaScript");
            }

            wait.until(ExpectedConditions.urlContains("BookTicketPage"));
            Constant.logInfo("Đã chuyển sang trang đặt vé");
            return new BookTicketPage();
        } catch (Exception e) {
            Constant.logError("Lỗi khi nhấp liên kết Book ticket: " + e.getMessage());
            throw new RuntimeException("Không thể nhấp liên kết Book ticket: " + e.getMessage());
        }
    }
}