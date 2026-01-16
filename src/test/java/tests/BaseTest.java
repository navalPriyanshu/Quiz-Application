package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import utils.TestUtils;

import java.io.File;
import java.time.Duration;

/**
 * Base test class providing common setup and teardown for all test classes.
 */
public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected TestUtils testUtils;

    // Quiz application URL - using file protocol for local HTML
    protected static final String BASE_URL;

    static {
        String projectPath = System.getProperty("user.dir");
        // Handle both running from selenium-tests and from parent directory
        if (projectPath.endsWith("selenium-tests")) {
            projectPath = projectPath.replace("\\selenium-tests", "").replace("/selenium-tests", "");
        }
        BASE_URL = "file:///" + projectPath.replace("\\", "/") + "/index.html";
    }

    @BeforeClass
    public void setUp() {
        System.out.println("Setting up WebDriver...");

        // Set ChromeDriver path to local file
        String chromeDriverPath = System.getProperty("user.dir") + "\\chromedriver.exe";
        System.out.println("Using ChromeDriver at: " + chromeDriverPath);
        System.setProperty("webdriver.chrome.driver", chromeDriverPath);

        // Configure Chrome options
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        System.out.println("Launching Chrome browser...");

        // Initialize WebDriver
        driver = new ChromeDriver(options);

        System.out.println("Chrome browser launched successfully!");

        // Set implicit wait
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Initialize explicit wait
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Initialize test utilities
        testUtils = new TestUtils(driver);

        // Create output directories
        createOutputDirectories();

        // Log test start
        testUtils.log("Test setup completed. Browser launched.");
        testUtils.log("Base URL: " + BASE_URL);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            testUtils.log("Test teardown - closing browser.");
            driver.quit();
        }
    }

    /**
     * Creates required output directories for screenshots and logs.
     */
    private void createOutputDirectories() {
        String[] directories = {
                "test-output/screenshots",
                "test-output/logs",
                "test-output/reports"
        };

        for (String dir : directories) {
            File directory = new File(dir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
        }
    }

    /**
     * Get the URL for a specific page.
     */
    protected String getPageUrl(String pageName) {
        return BASE_URL.replace("index.html", pageName);
    }
}
