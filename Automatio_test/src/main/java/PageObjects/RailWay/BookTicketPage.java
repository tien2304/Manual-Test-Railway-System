package PageObjects.RailWay;

import Common.Common.Utilities;
import Common.Constant.Constant;
import DataObjects.Ticket;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookTicketPage {
    private final By dateDropdown = By.xpath("//select[@name='Date']");
    private final By departStationDropdown = By.xpath("//select[@name='DepartStation']");
    private final By arriveStationDropdown = By.xpath("//select[@name='ArriveStation']");
    private final By seatTypeDropdown = By.xpath("//select[@name='SeatType']");
    private final By ticketAmountDropdown = By.xpath("//select[@name='TicketAmount']");
    private final By bookTicketButton = By.xpath("//input[@type='submit']");
    private final By successMessage = By.xpath("//h1[contains(text(),'Ticket booked successfully')]");
    private final By bookedTicketInfo = By.xpath("//table[@class='MyTable WideTable']//tr[@class='OddRow']");

    public void bookTicket(Ticket ticket) {
        System.out.println("Bắt đầu đặt vé");
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));

        System.out.println("Chọn ngày khởi hành: " + ticket.getDate());
        try {
            WebElement dateElement = wait.until(ExpectedConditions.visibilityOfElementLocated(dateDropdown));
            wait.until(ExpectedConditions.elementToBeClickable(dateElement));

            Select dateSelect = new Select(dateElement);
            List<WebElement> dateOptions = dateSelect.getOptions();
            System.out.println("Available date options:");
            for (WebElement option : dateOptions) {
                System.out.println(" - " + option.getText());
            }

            Utilities.selectDropdownByVisibleText(dateDropdown, ticket.getDate());

            String selectedDate = dateSelect.getFirstSelectedOption().getText();
            if (!selectedDate.equals(ticket.getDate())) {
                System.out.println("Selected date does not match: Expected " + ticket.getDate() + ", Got " + selectedDate);
                for (WebElement option : dateOptions) {
                    if (option.getText().trim().equals(ticket.getDate().trim())) {
                        dateSelect.selectByVisibleText(option.getText());
                        System.out.println("Manually selected date: " + option.getText());
                        break;
                    }
                }
            }
            System.out.println("Đã chọn ngày khởi hành thành công: " + ticket.getDate());
        } catch (Exception e) {
            System.out.println("Failed to select date: " + ticket.getDate());
            System.out.println("Error: " + e.getMessage());
            throw new RuntimeException("Cannot select date: " + ticket.getDate() + ". Available options logged above.");
        }

        System.out.println("Chọn ga đi: " + ticket.getDepart());
        Utilities.selectDropdownByVisibleText(departStationDropdown, ticket.getDepart());
        System.out.println("Đã chọn ga đi thành công");

        wait.until(ExpectedConditions.presenceOfElementLocated(arriveStationDropdown));
        wait.until(ExpectedConditions.elementToBeClickable(arriveStationDropdown));
        wait.until(ExpectedConditions.stalenessOf(Constant.WEBDRIVER.findElement(arriveStationDropdown)));
        wait.until(ExpectedConditions.presenceOfElementLocated(arriveStationDropdown));

        System.out.println("Chọn ga đến: " + ticket.getArrive());
        Utilities.selectDropdownByVisibleText(arriveStationDropdown, ticket.getArrive());
        System.out.println("Đã chọn ga đến thành công");

        System.out.println("Chọn loại ghế: " + ticket.getType());
        Utilities.selectDropdownByVisibleText(seatTypeDropdown, ticket.getType());
        System.out.println("Đã chọn loại ghế thành công");

        System.out.println("Chọn số lượng vé: " + ticket.getAmount());
        Utilities.selectDropdownByVisibleText(ticketAmountDropdown, ticket.getAmount());
        System.out.println("Đã chọn số lượng vé thành công");

        System.out.println("Nhấp nút đặt vé");
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(bookTicketButton));
        button.click();
        System.out.println("Đã nhấp nút đặt vé");
    }

    public String getSuccessMessage() {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).getText();
    }

    public boolean isBookedTicketInfoCorrect(Ticket ticket) {
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(Constant.DEFAULT_TIMEOUT));
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(bookedTicketInfo));
        String depart = row.findElement(By.xpath(".//td[1]")).getText();
        String arrive = row.findElement(By.xpath(".//td[2]")).getText();
        String seatType = row.findElement(By.xpath(".//td[3]")).getText();
        String date = row.findElement(By.xpath(".//td[4]")).getText();
        String amount = row.findElement(By.xpath(".//td[7]")).getText();

        String expectedDate = ticket.getDate();
        try {
            LocalDate parsedDate = LocalDate.parse(ticket.getDate(), DateTimeFormatter.ofPattern("M/d/yyyy"));
            DateTimeFormatter tableFormatter = DateTimeFormatter.ofPattern("M/d/yyyy");
            expectedDate = parsedDate.format(tableFormatter);
        } catch (Exception e) {
            System.out.println("Date format mismatch in ticket verification: " + ticket.getDate());
        }

        boolean isCorrect = depart.equals(ticket.getDepart()) &&
                arrive.equals(ticket.getArrive()) &&
                seatType.equals(ticket.getType()) &&
                date.equals(expectedDate) &&
                amount.equals(ticket.getAmount());

        if (!isCorrect) {
            System.out.println("Ticket info mismatch: ");
            System.out.println("Expected: Depart=" + ticket.getDepart() + ", Arrive=" + ticket.getArrive() +
                    ", SeatType=" + ticket.getType() + ", Date=" + expectedDate + ", Amount=" + ticket.getAmount());
            System.out.println("Actual: Depart=" + depart + ", Arrive=" + arrive +
                    ", SeatType=" + seatType + ", Date=" + date + ", Amount=" + amount);
        }

        return isCorrect;
    }
}

