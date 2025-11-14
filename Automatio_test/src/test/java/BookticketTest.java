import Common.Constant.Constant;
import DataObjects.Ticket;
import DataObjects.User;
import DataObjects.enumData.SeatType;
import DataObjects.enumData.Station;
import DataObjects.enumData.TicketAmount;
import PageObjects.RailWay.BookTicketPage;
import PageObjects.RailWay.HomePage;
import PageObjects.RailWay.LoginPage;
import PageObjects.RailWay.TimetablePage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookticketTest {
    private HomePage homePage;
    private LoginPage loginPage;
    private User validUser;
    private Ticket ticket;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
        Constant.WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        Constant.WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        System.out.println("Navigating to: " + Constant.RAILWAY_URL);
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        System.out.println("Page title: " + Constant.WEBDRIVER.getTitle());
        homePage = new HomePage();
        loginPage = homePage.gotoLoginPage();
        validUser = new User(Constant.USERNAME,Constant.PASSWORD);
        loginPage.login(validUser.getUsername(), validUser.getPassword());
    }



    @Test(description = "TC14 - Người dùng có thể đặt 1 vé tại một thời điểm")
    public void TC14() {
        // Điều hướng đến trang đặt vé
        BookTicketPage bookTicketPage = homePage.gotoBookTicketPage();

        // Tạo ngày khởi hành (5 ngày sau hiện tại) với định dạng M/d/yyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
        String departDate = LocalDate.now().plusDays(5).format(formatter);
        System.out.println("Ngày khởi hành: " + departDate);

        // Tạo đối tượng vé với thông tin theo TC14
        ticket = new Ticket(departDate, Station.HUE.getValue(), Station.NHA_TRANG.getValue(),
                SeatType.SOFT_BED_AC.getValue(), TicketAmount.ONE.getValue());
        System.out.println("Thông tin vé: Ngày=" + ticket.getDate() +
                ", Ga đi=" + ticket.getDepart() +
                ", Ga đến=" + ticket.getArrive() +
                ", Loại ghế=" + ticket.getType() +
                ", Số lượng=" + ticket.getAmount());

        bookTicketPage.bookTicket(ticket);

        String successMessage = bookTicketPage.getSuccessMessage();
        Assert.assertEquals(successMessage, "Ticket booked successfully!",
                "Thông báo thành công không đúng: " + successMessage);

        Assert.assertTrue(bookTicketPage.isBookedTicketInfoCorrect(ticket),
                "Thông tin vé hiển thị không chính xác");
    }
    @Test(description = "TC15 - User can open 'Book ticket' page by clicking on 'Book ticket' link in 'Train timetable' page")
    public void TC15() {
        TimetablePage timetablePage = homePage.gotoTimetablePage();
        Constant.logInfo("Đã mở trang thời gian tàu");
        BookTicketPage bookTicketPage = timetablePage.clickBookTicketLink();
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        WebElement departDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//select[@name='DepartStation']")));
        String selectedDepartFrom = new Select(departDropdown).getFirstSelectedOption().getText();
        WebElement arriveDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//select[@name='ArriveStation']")));
        String selectedArriveAt = new Select(arriveDropdown).getFirstSelectedOption().getText();

        Constant.logInfo("Ga khởi hành: " + selectedDepartFrom + ", Ga đến: " + selectedArriveAt);
        Assert.assertEquals(selectedDepartFrom, Station.HUE.getValue(), "Ga khởi hành không phải Huế");
        Assert.assertEquals(selectedArriveAt, Station.SAIGON.getValue(), "Ga đến không phải Sài Gòn");
        WebElement bookTicketButton = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='submit']")));
        Assert.assertTrue(bookTicketButton.isDisplayed(), "Nút đặt vé không hiển thị");
    }
    @AfterMethod
    public void tearDown() {
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }
    }
}