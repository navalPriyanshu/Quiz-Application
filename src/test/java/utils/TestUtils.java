package utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;

/**
 * Utility class providing common test helper methods.
 */
public class TestUtils {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String SCREENSHOT_DIR = "test-output/screenshots/";
    private static final String LOG_FILE = "test-output/logs/test-execution.log";
    private static PrintWriter logWriter;

    static {
        try {
            // Initialize log file
            File logFile = new File(LOG_FILE);
            logFile.getParentFile().mkdirs();
            logWriter = new PrintWriter(new FileWriter(logFile, true));
        } catch (IOException e) {
            System.err.println("Failed to initialize log file: " + e.getMessage());
        }
    }

    public TestUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Takes a screenshot and saves it with the given name.
     * 
     * @param screenshotName Name for the screenshot file
     * @return Path to the saved screenshot
     */
    public String takeScreenshot(String screenshotName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = screenshotName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            File destination = new File(filePath);
            destination.getParentFile().mkdirs();
            FileUtils.copyFile(source, destination);

            log("Screenshot saved: " + filePath);
            return filePath;
        } catch (Exception e) {
            log("ERROR: Failed to take screenshot - " + e.getMessage());
            return null;
        }
    }

    /**
     * Logs a message to both console and log file.
     * 
     * @param message Message to log
     */
    public void log(String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String logMessage = "[" + timestamp + "] " + message;

        System.out.println(logMessage);

        if (logWriter != null) {
            logWriter.println(logMessage);
            logWriter.flush();
        }
    }

    /**
     * Waits for an element to be visible.
     * 
     * @param locator Element locator
     * @return WebElement once visible
     */
    public WebElement waitForElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for an element to be clickable.
     * 
     * @param locator Element locator
     * @return WebElement once clickable
     */
    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Clicks an element after waiting for it to be clickable.
     * Uses JavaScript click if regular click fails.
     * 
     * @param locator Element locator
     */
    public void click(By locator) {
        WebElement element = waitForClickable(locator);
        try {
            // Scroll element into view first
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
            pause(200);
            element.click();
        } catch (Exception e) {
            // Fallback to JavaScript click
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    /**
     * Gets text from an element.
     * 
     * @param locator Element locator
     * @return Element text
     */
    public String getText(By locator) {
        return waitForElement(locator).getText();
    }

    /**
     * Selects an option from a dropdown by visible text.
     * 
     * @param locator     Dropdown element locator
     * @param visibleText Text to select
     */
    public void selectByVisibleText(By locator, String visibleText) {
        WebElement dropdown = waitForElement(locator);
        Select select = new Select(dropdown);
        select.selectByVisibleText(visibleText);
    }

    /**
     * Selects an option from a dropdown by value.
     * 
     * @param locator Dropdown element locator
     * @param value   Value to select
     */
    public void selectByValue(By locator, String value) {
        WebElement dropdown = waitForElement(locator);
        Select select = new Select(dropdown);
        select.selectByValue(value);
    }

    /**
     * Checks if an element is displayed.
     * 
     * @param locator Element locator
     * @return true if element is displayed
     */
    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Waits for page to load completely.
     */
    public void waitForPageLoad() {
        wait.until(driver -> ((JavascriptExecutor) driver)
                .executeScript("return document.readyState").equals("complete"));
    }

    /**
     * Scrolls an element into view.
     * 
     * @param locator Element locator
     */
    public void scrollIntoView(By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    /**
     * Highlights an element briefly for visual confirmation.
     * 
     * @param locator Element locator
     */
    public void highlightElement(By locator) {
        WebElement element = driver.findElement(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].style.border='3px solid red'", element);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        js.executeScript("arguments[0].style.border=''", element);
    }

    /**
     * Gets the current page title.
     * 
     * @return Page title
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Gets the current page URL.
     * 
     * @return Page URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Adds a small delay for visual demo purposes.
     * 
     * @param milliseconds Delay duration
     */
    public void pause(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Closes the log writer.
     */
    public static void closeLogWriter() {
        if (logWriter != null) {
            logWriter.close();
        }
    }
}
