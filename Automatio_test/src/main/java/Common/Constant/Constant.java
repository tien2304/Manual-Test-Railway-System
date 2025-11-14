package Common.Constant;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constant {
    private static final Logger logger = LoggerFactory.getLogger(Constant.class);

    public static final String RAILWAY_URL = "http://railwayb1.somee.com/Page/HomePage.cshtml";
    public static final String  USERNAME="tranthuytien043343due@gmail.com";
    public static final String  PASSWORD="abc12345";
    public static final long SHORT_TIMEOUT = 5;
    public static final long DEFAULT_TIMEOUT = 10;
    public static final long LONG_TIMEOUT = 20;
    public static WebDriver WEBDRIVER;

    public static final String DYNAMIC_MENU_ITEM = "//a[@href='%s.cshtml']/span[text()='%s']";
    public static final String CONTENT_ELEMENT = "//div[@id='content']";
    public static final String ERROR_MESSAGE = "p.message.error.LoginForm";
    public static final String REGISTER_ERROR_MESSAGE = "p.message.error";

    public static final String SUCCESS_MESSAGE = "h1[align='center']";
    public static final String TICKET_ROW_BY_ID = "//table[@class='MyTable']//tr[td[1][contains(text(),'%s')]]";
    public static final String TICKET_CELL_BY_COLUMN = TICKET_ROW_BY_ID + "/td[count(//table[@class='MyTable']//th[text()='%s']/preceding-sibling::th) + 1]";

    public static void logInfo(String message) {
        logger.info(message);
    }

    public static void logError(String message) {
        logger.error(message);
    }
}