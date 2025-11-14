import Common.Constant.Constant;
import DataObjects.Ticket;
import DataObjects.User;
import DataObjects.enumData.SeatType;
import DataObjects.enumData.Station;
import DataObjects.enumData.TicketAmount;
import PageObjects.RailWay.BookTicketPage;
import PageObjects.RailWay.HomePage;
import PageObjects.RailWay.LoginPage;
import PageObjects.RailWay.MyTicketPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MyTicketTest {
    private HomePage homePage;
    private LoginPage loginPage;
    private User validUser;
    private Ticket ticket;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
        Constant.WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constant.LONG_TIMEOUT));
        Constant.WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        homePage = new HomePage();
        loginPage = homePage.gotoLoginPage();
        validUser = new User("linhlinh123@gmail.com", "123456789");
        loginPage.login(validUser.getUsername(), validUser.getPassword());
    }

    @Test(description = "TC16 - User can cancel a ticket")
    public void TC16() {
        BookTicketPage bookTicketPage = homePage.gotoBookTicketPage();
        System.out.println("Navigated to Book Ticket page: " + Constant.WEBDRIVER.getCurrentUrl());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
        String departDate = LocalDate.now().plusDays(5).format(formatter);
        System.out.println("Ngày khởi hành: " + departDate);
        ticket = new Ticket(departDate, Station.HUE.getValue(), Station.NHA_TRANG.getValue(),
                SeatType.SOFT_BED_AC.getValue(), TicketAmount.ONE.getValue());
        bookTicketPage.bookTicket(ticket);
        MyTicketPage myTicketPage = homePage.gotoMyTicketPage();
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        String rowXpath = String.format(
                "//table[@class='MyTable']//tr[td[2][text()='%s'] and td[3][text()='%s'] and td[5][text()='%s']]", ticket.getDepart(), ticket.getArrive(), ticket.getDate());

        WebElement ticketRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(rowXpath)));
        WebElement cancelButton = ticketRow.findElement(By.xpath(".//input[@type='button' and @value='Cancel']"));
        String onclick = cancelButton.getAttribute("onclick");
        String ticketId = onclick.replaceAll(".*DeleteTicket\\((\\d+)\\);.*", "$1");
        System.out.println("Extracted Ticket ID: " + ticketId);
        ticket.setId(ticketId);
        myTicketPage.cancelTicket(ticketId);
        Assert.assertFalse(myTicketPage.isTicketPresent(ticketId), "Ticket was not canceled successfully");
    }

    @AfterMethod
    public void tearDown() {
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }
    }
}