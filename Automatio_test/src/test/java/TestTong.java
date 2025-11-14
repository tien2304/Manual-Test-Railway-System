import Common.Common.Utilities;
import Common.Constant.Constant;
import DataObjects.Ticket;
import DataObjects.User;
import DataObjects.enumData.SeatType;
import DataObjects.enumData.Station;
import DataObjects.enumData.TicketAmount;
import PageObjects.RailWay.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static Common.Constant.Constant.WEBDRIVER;

public class TestTong  {
    private HomePage homePage;
    private LoginPage loginPage;
    private ChangePasswordPage changePasswordPage;
    private RegisterPage registerPage;
    private ForgotPasswordPage forgotPasswordPage;
    private BookTicketPage bookTicketPage;
    private MyTicketPage myTicketPage;
    private TimetablePage timetablePage;
    private User validUser;
    private User unactivatedUser;
    private User changePasswordUser;

    private Ticket ticket;
    private Object WebDriver;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
        Constant.WEBDRIVER.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constant.LONG_TIMEOUT));
        Constant.WEBDRIVER.manage().timeouts().implicitlyWait(Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        Constant.WEBDRIVER.get(Constant.RAILWAY_URL);
        homePage = new HomePage();
        loginPage = new LoginPage();
        registerPage = new RegisterPage();
        changePasswordPage = new ChangePasswordPage();
        forgotPasswordPage = new ForgotPasswordPage();
        bookTicketPage = new BookTicketPage();
        timetablePage = new TimetablePage();
        myTicketPage = new MyTicketPage();
        validUser = new User("bookve123@gmail.com", "abc123456");
        unactivatedUser = new User("linh@gmail.com", "12345");
        changePasswordUser = new User("changepass123@gmail.com", "initial123456"); // Initialize separate user for TC09
    }

    @Test(description = "TC01 - User can log into Railway with valid username and password")
    public void TC01() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(validUser.getUsername(), validUser.getPassword());
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        String contentText = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(Constant.CONTENT_ELEMENT))).getText();
        Assert.assertTrue(contentText.contains("Welcome"), "Welcome message not displayed");
    }

    @Test(description = "TC02 - User can't login with blank 'Username' textbox")
    public void TC02() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login("", validUser.getPassword());
        String expectedMsg = "There was a problem with your login and/or errors exist in your form.";
        String actualMsg = loginPage.getErrorMessage();
        Assert.assertEquals(actualMsg, expectedMsg, "Error message not displayed correctly");
    }

    @Test(description = "TC03 - User cannot log into Railway with invalid password")
    public void TC03() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(validUser.getUsername(), "");
        String expectedMsg = "There was a problem with your login and/or errors exist in your form.";
        String actualMsg = loginPage.getErrorMessage();
        Assert.assertEquals(actualMsg, expectedMsg, "Error message not displayed correctly");
    }

    @Test(description = "TC04 - Login page displays when un-logged User clicks on 'Book ticket' tab")
    public void TC04() {
        homePage.open();
        homePage.gotoBookTicketPage();
        String currentUrl = Constant.WEBDRIVER.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("Login"), "Login page not displayed");
    }

    @Test(description = "TC05 - System shows message when user enters wrong password several times")
    public void TC05() {
        loginPage = homePage.gotoLoginPage();
        for (int i = 1; i <= 4; i++) {
            System.out.println("Login attempt " + i + " with wrong password");
            loginPage.login(validUser.getUsername(), "");
            new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(Constant.ERROR_MESSAGE)));
        }
        String expectedMsg = "You have used 4 out of 5 login attempts. After all 5 have been used, you will be unable to login for 15 minutes.";
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMsg, "Error message not displayed correctly");
    }

    @Test(description = "TC06 - Additional pages display once user logged in")
    public void TC06() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(validUser.getUsername(), validUser.getPassword());
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='menu']//a[@href='/Page/ManageTicket.cshtml']"))).isDisplayed(), "My ticket tab not displayed");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='menu']//a[@href='/Account/ChangePassword.cshtml']"))).isDisplayed(), "Change password tab not displayed");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='menu']//a[@href='/Account/Logout']"))).isDisplayed(), "Logout tab not displayed");

        Constant.WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Page/ManageTicket.cshtml']")).click();
        wait.until(ExpectedConditions.urlContains("/Page/ManageTicket.cshtml"));
        Assert.assertTrue(Constant.WEBDRIVER.getCurrentUrl().contains("/Page/ManageTicket.cshtml"), "Not redirected to My Ticket page");

        homePage.open();
        Constant.WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Account/ChangePassword.cshtml']")).click();
        wait.until(ExpectedConditions.urlContains("/Account/ChangePassword.cshtml"));
        Assert.assertTrue(Constant.WEBDRIVER.getCurrentUrl().contains("/Account/ChangePassword.cshtml"), "Not redirected to Change Password page");
    }

    @Test(description = "TC08 - User can't login with an account hasn't been activated")
    public void TC08() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(unactivatedUser.getUsername(), unactivatedUser.getPassword());
        String expectedMsg = "Invalid username or password. Please try again.";
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMsg, "Error message not displayed correctly");
    }

    @Test(description = "TC07 - User can create new account")
    public void TC07() {
        registerPage = homePage.gotoRegisterPage();
        String randomEmail = Utilities.generateRandomEmail();
        String password = "Test@1234";
        String pid = "123456789";
        registerPage.register(randomEmail, password, password, pid);
        String expectedMsg = "Thank you for registering your account";
        String actualMsg = registerPage.getSuccessMessage();
        Assert.assertEquals(actualMsg.trim(), expectedMsg, "Success message not displayed correctly");
    }

    @Test(description = "TC10 - User can't create account with 'Confirm password' not matching 'Password'")
    public void TC10() {
        registerPage = homePage.gotoRegisterPage();
        registerPage.register("tlinh12345@gmail.com", "123456789", "987654321", "1234567889");
        String expectedMsg = "There're errors in the form. Please correct the errors and try again.";
        String actualMsg = registerPage.getErrorMessage();
        Assert.assertEquals(actualMsg.trim(), expectedMsg, "Error message not displayed correctly for mismatched password");
    }

    @Test(description = "TC11 - User can't create account while password and PID fields are empty")
    public void TC11() {
        registerPage = homePage.gotoRegisterPage();
        registerPage.register("tlinh12345@gmail.com", "", "", "");
        String expectedFormMsg = "There're errors in the form. Please correct the errors and try again.";
        Assert.assertEquals(registerPage.getErrorMessage().trim(), expectedFormMsg, "General error message not correct");
        String expectedPasswordError = "Invalid password length";
        Assert.assertEquals(registerPage.getErrorPasswordMessage().trim(), expectedPasswordError, "Password error message not correct");
        String expectedPidError = "Invalid ID length";
        Assert.assertEquals(registerPage.getPidErrorMessage().trim(), expectedPidError, "PID error message not correct");
    }
    @Test(description = "TC12 - Errors display when password reset token is blank")
    public void TC12() {
        loginPage.open();
        forgotPasswordPage = loginPage.gotoForgotPasswordPage();
        forgotPasswordPage.requestResetInstructions("vothituyetngan46@@gmail.com");
    }

    @Test(description = "TC13 - Errors display if password and confirm password don't match when resetting password")
    public void TC13() {
        loginPage.open();
        forgotPasswordPage = loginPage.gotoForgotPasswordPage();
        forgotPasswordPage.requestResetInstructions("vothituyetngan46@gmail.com");
    }

    @Test(description = "TC09 - User can change password")
    public void TC09() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(changePasswordUser.getUsername(), changePasswordUser.getPassword()); // Use separate user
        changePasswordPage = homePage.gotoChangePassword();
        changePasswordPage.changePassword("initial123456", "abc123456", "abc123456");
        String expectedMsg = "Your password has been updated!";
        Assert.assertEquals(changePasswordPage.getSuccessMessage(), expectedMsg, "Success message not displayed correctly");

        changePasswordPage.changePassword("abc123456", "initial123456", "initial123456");
        Assert.assertEquals(changePasswordPage.getSuccessMessage(), expectedMsg, "Password revert failed");
    }
    @Test(description = "TC14 - User can book 1 ticket at a time")
    public void TC14() {
        BookTicketPage bookTicketPage = homePage.gotoBookTicketPage();
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
        String departDate = null;
        LocalDate startDate = LocalDate.now().plusDays(3);
        int maxAttempts = 10;

        for (int i = 0; i < maxAttempts; i++) {
            String dateToCheck = startDate.plusDays(i).format(formatter);
            ticket = new Ticket(dateToCheck, "Sài Gòn", "Nha Trang",
                    SeatType.SOFT_BED_AC.getValue(), TicketAmount.ONE.getValue());

            try {
                bookTicketPage.bookTicket(ticket);
                if ("Ticket booked successfully!".equals(bookTicketPage.getSuccessMessage())) {
                    departDate = dateToCheck;
                    System.out.println("Ngày " + departDate + " có chuyến khả dụng từ Sài Gòn.");
                    break;
                }
            } catch (Exception e) {
                System.out.println("Ngày " + dateToCheck + " không có chuyến khả dụng từ Sài Gòn: " + e.getMessage());
                Constant.WEBDRIVER.navigate().refresh();
            }
        }

        if (departDate == null) {
            Assert.fail("Không tìm thấy ngày nào có chuyến từ Sài Gòn đến Nha Trang trong " + maxAttempts + " ngày tới.");
        }

        ticket = new Ticket(departDate, "Sài Gòn", "Nha Trang",
                SeatType.SOFT_BED_AC.getValue(), TicketAmount.ONE.getValue());
        System.out.println("Thông tin vé: Ngày=" + ticket.getDate() +
                ", Ga đi=" + ticket.getDepart() +
                ", Ga đến=" + ticket.getArrive() +
                ", Loại ghế=" + ticket.getType() +
                ", Số lượng=" + ticket.getAmount());

        bookTicketPage.bookTicket(ticket);
        Assert.assertEquals(bookTicketPage.getSuccessMessage(), "Ticket booked successfully!");
        Assert.assertTrue(bookTicketPage.isBookedTicketInfoCorrect(ticket));
    }
    @Test(description = "TC15 - User can open 'Book ticket' page by clicking on 'Book ticket' link in 'Train timetable' page")
    public void TC15() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(validUser.getUsername(), validUser.getPassword());
        timetablePage = homePage.gotoTimetablePage();
        Constant.logInfo("Đã mở trang thời gian tàu");
        bookTicketPage = timetablePage.clickBookTicketLink();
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

    @Test(description = "TC16 - User can cancel a ticket")
    public void TC16() {
        loginPage = homePage.gotoLoginPage();
        loginPage.login(validUser.getUsername(), validUser.getPassword());
        bookTicketPage = homePage.gotoBookTicketPage();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
        String departDate = LocalDate.now().plusDays(5).format(formatter);
        System.out.println("Ngày khởi hành: " + departDate);
        ticket = new Ticket(departDate, Station.SAIGON.getValue(), Station.NHA_TRANG.getValue(),
                SeatType.SOFT_BED_AC.getValue(), TicketAmount.ONE.getValue());
        bookTicketPage.bookTicket(ticket);
        myTicketPage = homePage.gotoMyTicketPage();
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        String rowXpath = String.format(
                "//table[@class='MyTable']//tr[td[2][text()='%s'] and td[3][text()='%s'] and td[5][text()='%s'] and td[9][text()='%s']]",
                ticket.getDepart(), ticket.getArrive(), ticket.getDate(), ticket.getAmount());

        try {
            WebElement ticketRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(rowXpath)));
            System.out.println("Found ticket row: " + ticketRow.getText());
            WebElement cancelButton = ticketRow.findElement(By.xpath(".//input[@type='button' and @value='Cancel']"));
            String onclick = cancelButton.getAttribute("onclick");
            String ticketId = onclick.replaceAll(".*DeleteTicket\\((\\d+)\\);.*", "$1");
            System.out.println("Extracted Ticket ID: " + ticketId);
            ticket.setId(ticketId);
            myTicketPage.cancelTicket(ticketId);
            Assert.assertFalse(myTicketPage.isTicketPresent(ticketId), "Ticket was not canceled successfully");
        } catch (Exception e) {
            System.out.println("Failed to find ticket row with XPath: " + rowXpath);
            System.out.println("Error: " + e.getMessage());
            throw new RuntimeException("Cannot find ticket row for cancellation");
        }
    }


    @AfterMethod
    public void tearDown() {
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }

    }
    public void Aftermethod (ITestResult result) throws IOException
    {
        if(ITestResult.FAILURE==result.getStatus())
        {
            File screenshotfile = ((TakesScreenshot) WebDriver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(screenshotfile,new File ("D:\\screen"));
        }
    }
}