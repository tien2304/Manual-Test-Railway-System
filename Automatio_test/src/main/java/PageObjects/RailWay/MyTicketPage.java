package PageObjects.RailWay;

import Common.Constant.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MyTicketPage {

    private final By tableTickets = By.xpath("//table[@class='MyTable']");

    public void cancelTicket(String ticketId) {
        System.out.println("Attempting to cancel ticket with ID: " + ticketId);
        String cancelButtonXpath = String.format(
                "//table[@class='MyTable']//tr//input[@type='button' and @value='Cancel' and @onclick=\"DeleteTicket(%s);\"]",
                ticketId);
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(20));
        WebElement table = wait.until(ExpectedConditions.visibilityOfElementLocated(tableTickets));
        List<WebElement> rows = table.findElements(By.xpath(".//tr"));
        System.out.println("My Ticket table content:");
        for (WebElement row : rows) {
            List<WebElement> columns = row.findElements(By.xpath(".//td"));
            if (!columns.isEmpty()) {
                System.out.println("Row: " + columns.get(0).getText() + " | Columns: " + columns.size());
                for (int i = 0; i < columns.size(); i++) {
                    System.out.println("  Column " + (i + 1) + ": " + columns.get(i).getText());
                }
                try {
                    WebElement cancel = row.findElement(By.xpath(".//input[@type='button' and @value='Cancel']"));
                    System.out.println("Cancel button found in row " + columns.get(0).getText() +
                            " with onclick: " + cancel.getAttribute("onclick"));
                } catch (Exception e) {
                    System.out.println("No Cancel button in row " + columns.get(0).getText());
                }
            }
        }

        try {
            WebElement cancelButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(cancelButtonXpath)));
            System.out.println("Found Cancel button for ticket ID: " + ticketId);
            cancelButton.click();
        } catch (Exception e) {
            System.out.println("Failed to find Cancel button with XPath: " + cancelButtonXpath);
            System.out.println("Error: " + e.getMessage());
            System.out.println("Page source snippet: ");
            System.out.println(Constant.WEBDRIVER.getPageSource().substring(0, Math.min(1000, Constant.WEBDRIVER.getPageSource().length())));
            throw new RuntimeException("Cannot find Cancel button for ticket ID: " + ticketId);
        }

        try {
            wait.until(ExpectedConditions.alertIsPresent());
            Constant.WEBDRIVER.switchTo().alert().accept();
            System.out.println("Accepted confirmation alert for ticket cancellation");
        } catch (Exception e) {
            System.out.println("No alert present after clicking Cancel button");
            throw new RuntimeException("Failed to handle cancellation alert for ticket ID: " + ticketId);
        }

        try {
            String ticketRowXpath = String.format(
                    "//table[@class='MyTable']//tr[.//input[@type='button' and @value='Cancel' and @onclick='DeleteTicket(%s);']]",
                    ticketId);
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(ticketRowXpath)));
            System.out.println("Ticket row with ID " + ticketId + " is no longer visible");
        } catch (Exception e) {
            System.out.println("Ticket row with ID " + ticketId + " is still visible after cancellation");
            System.out.println("Error: " + e.getMessage());
        }
    }
    public boolean isTicketPresent(String ticketId) {
        System.out.println("Checking if ticket with ID " + ticketId + " is present");
        String ticketRowXpath = String.format(
                "//table[@class='MyTable']//tr[.//input[@type='button' and @value='Cancel' and @onclick='DeleteTicket(%s);']]",
                ticketId);
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(20));

        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(tableTickets));
            System.out.println("Refreshed My Ticket table");
        } catch (Exception e) {
            System.out.println("Failed to refresh My Ticket table: " + e.getMessage());
        }

        try {
            WebElement ticketRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ticketRowXpath)));
            System.out.println("Ticket with ID " + ticketId + " is still present");
            System.out.println("Row details: " + ticketRow.getText());
            return true;
        } catch (Exception e) {
            System.out.println("Ticket with ID " + ticketId + " is not present");
            return false;
        }
    }
}