package PageObjects.RailWay;

import Common.Constant.Constant;
import DataObjects.enumData.MainMenu;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class GeneralPage {

    public WebElement getDynamicMenuItem(MainMenu menu) {
        String pagePath = getPagePath(menu);
        String xpath = String.format(Constant.DYNAMIC_MENU_ITEM, pagePath, menu.getValue());
        Constant.logInfo("Tìm liên kết menu với XPath: " + xpath);
        try {
            return new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT))
                    .until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        } catch (Exception e) {
            Constant.logError("Không tìm thấy liên kết menu: " + xpath);
            throw new RuntimeException("Không tìm thấy liên kết menu: " + e.getMessage());
        }
    }

    private String getPagePath(MainMenu menu) {
        switch (menu) {
            case LOGIN: return "/Account/Login";
            case REGISTER: return "/Account/Register";
            case BOOK_TICKET: return "/Page/BookTicketPage";
            case MY_TICKET: return "/Page/ManageTicket";
            case CHANGE_PASSWORD: return "/Account/ChangePassword";
            case TIME_TABLE: return "TrainTimeListPage";
            case TICKET_PRICE: return "/Page/TicketPrice";
            case FAQ: return "/Page/FAQ";
            case CONTACT: return "/Page/Contact";
            case HOME:
            default: return "/Page/HomePage";
        }
    }

    public LoginPage gotoLoginPage() {
        getDynamicMenuItem(MainMenu.LOGIN).click();
        return new LoginPage();
    }

    public RegisterPage gotoRegisterPage() {
        getDynamicMenuItem(MainMenu.REGISTER).click();
        return new RegisterPage();
    }

    public BookTicketPage gotoBookTicketPage() {
        getDynamicMenuItem(MainMenu.BOOK_TICKET).click();
        return new BookTicketPage();
    }

    public TimetablePage gotoTimetablePage() {
        Constant.logInfo("Điều hướng đến trang Timetable");
        getDynamicMenuItem(MainMenu.TIME_TABLE).click();
        new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT))
                .until(ExpectedConditions.urlContains("TrainTimeListPage"));
        Constant.logInfo("Đã mở trang TrainTimeListPage");
        return new TimetablePage();
    }

    public ChangePasswordPage gotoChangePassword() {
        getDynamicMenuItem(MainMenu.CHANGE_PASSWORD).click();
        return new ChangePasswordPage();
    }

    public MyTicketPage gotoMyTicketPage() {
        getDynamicMenuItem(MainMenu.MY_TICKET).click();
        return new MyTicketPage();
    }

    public void open() {
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.LONG_TIMEOUT))
                .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(@href, '/')]")));
    }
}