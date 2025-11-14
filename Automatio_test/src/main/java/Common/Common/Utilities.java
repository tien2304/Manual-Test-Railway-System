package Common.Common;

import Common.Constant.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Utilities {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String getDepartDateInFuture(int days) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM, yyyy", new Locale("vi", "VN"));
        String formattedDate = futureDate.format(formatter);
        System.out.println("Ngày khởi hành được tạo: " + formattedDate);
        return formattedDate;
    }

    public static String generateRandomEmail() {
        return "testuser" + System.currentTimeMillis() + "@gmail.com";
    }

    public static void selectDropdownByVisibleText(By locator, String text) {
        try {
            WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
            Select select = new Select(wait.until(ExpectedConditions.elementToBeClickable(locator)));
            System.out.println("Đang chọn giá trị: '" + text + "' từ dropdown: " + locator);

            select.getOptions().forEach(option -> System.out.println("Tùy chọn có sẵn: " + option.getText()));
            select.selectByVisibleText(text);
            System.out.println("Đã chọn thành công: '" + text + "'");
        } catch (Exception e) {
            System.err.println("Lỗi khi chọn '" + text + "' từ dropdown " + locator + ": " + e.getMessage());
            throw e;
        }
    }
}