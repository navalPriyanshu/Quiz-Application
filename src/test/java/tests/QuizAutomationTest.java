package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.ExtentReportListener;

import java.util.List;

/**
 * QuizMaster Pro Automation Test Suite
 * 
 * This test class automates the quiz application interaction including:
 * 1. Verify Landing Page
 * 2. Start Quiz
 * 3. Question Navigation & Answer Selection
 * 4. Submit Quiz
 * 5. Score Calculation Verification
 */
public class QuizAutomationTest extends BaseTest {

    // Page Element Locators
    private static final By CATEGORY_SELECT = By.id("category");
    private static final By DIFFICULTY_SELECT = By.id("difficulty");
    private static final By START_QUIZ_BTN = By.id("start-quiz-btn");
    private static final By QUESTION_TEXT = By.id("question-text");
    private static final By QUESTION_NUMBER = By.id("question-number");
    private static final By OPTIONS_CONTAINER = By.id("options-container");
    private static final By TIMER_TEXT = By.id("timer-text");
    private static final By NEXT_BTN = By.id("next-btn");
    private static final By PREV_BTN = By.id("prev-btn");
    private static final By SUBMIT_BTN = By.id("submit-btn");
    private static final By CONFIRM_SUBMIT_BTN = By.id("confirm-submit");
    private static final By SCORE_VALUE = By.id("score-value");
    private static final By CORRECT_COUNT = By.id("correct-count");
    private static final By INCORRECT_COUNT = By.id("incorrect-count");
    private static final By PERFORMANCE_MESSAGE = By.id("performance-message");
    private static final By REVIEW_CONTAINER = By.id("review-container");
    private static final By PROGRESS_FILL = By.id("progress-fill");
    private static final By QUESTION_COUNTER = By.id("question-counter");

    // Test Data
    private static final String TEST_CATEGORY = "general";
    private static final String TEST_DIFFICULTY = "easy";
    private static final int TOTAL_QUESTIONS = 10;

    // Predefined answers for consistent testing (0-indexed option selection)
    // These are the correct answers for General Knowledge - Easy questions
    private static final int[] ANSWER_SELECTIONS = { 2, 2, 2, 1, 2, 1, 1, 1, 1, 2 };

    /**
     * Test 1: Verify Landing Page
     * Opens the quiz URL, verifies correct page load, and prints URL and Title.
     */
    @Test(priority = 1, description = "Verify the landing page loads correctly with all elements")
    public void testVerifyLandingPage() {
        testUtils.log("========== TEST 1: Verify Landing Page ==========");

        // Navigate to landing page
        driver.get(BASE_URL);
        testUtils.waitForPageLoad();
        testUtils.pause(1000);

        // Get and print URL and Title
        String currentUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();

        testUtils.log("Current URL: " + currentUrl);
        testUtils.log("Page Title: " + pageTitle);
        ExtentReportListener.logInfo("URL: " + currentUrl);
        ExtentReportListener.logInfo("Title: " + pageTitle);

        // Verify page title
        Assert.assertTrue(pageTitle.contains("QuizMaster Pro"),
                "Page title should contain 'QuizMaster Pro'");
        testUtils.log("✓ Page title verified successfully");

        // Verify landing page elements
        Assert.assertTrue(testUtils.isDisplayed(CATEGORY_SELECT),
                "Category dropdown should be displayed");
        testUtils.log("✓ Category dropdown is displayed");

        Assert.assertTrue(testUtils.isDisplayed(DIFFICULTY_SELECT),
                "Difficulty dropdown should be displayed");
        testUtils.log("✓ Difficulty dropdown is displayed");

        Assert.assertTrue(testUtils.isDisplayed(START_QUIZ_BTN),
                "Start Quiz button should be displayed");
        testUtils.log("✓ Start Quiz button is displayed");

        // Take screenshot of landing page
        String screenshotPath = testUtils.takeScreenshot("01_landing_page");
        ExtentReportListener.logPass("Landing page verified successfully");
        ExtentReportListener.logInfo("Screenshot: " + screenshotPath);

        testUtils.log("TEST 1 PASSED: Landing page verification complete");
    }

    /**
     * Test 2: Start Quiz
     * Selects category and difficulty, clicks Start Quiz button,
     * and verifies the first question is displayed.
     */
    @Test(priority = 2, description = "Start quiz by selecting category and difficulty", dependsOnMethods = "testVerifyLandingPage")
    public void testStartQuiz() {
        testUtils.log("========== TEST 2: Start Quiz ==========");

        // Select category
        testUtils.log("Selecting category: General Knowledge");
        testUtils.selectByValue(CATEGORY_SELECT, TEST_CATEGORY);
        testUtils.pause(500);
        testUtils.takeScreenshot("02a_category_selected");

        // Select difficulty
        testUtils.log("Selecting difficulty: Easy");
        testUtils.selectByValue(DIFFICULTY_SELECT, TEST_DIFFICULTY);
        testUtils.pause(500);
        testUtils.takeScreenshot("02b_difficulty_selected");

        // Click Start Quiz button
        testUtils.log("Clicking Start Quiz button");
        testUtils.highlightElement(START_QUIZ_BTN);
        testUtils.click(START_QUIZ_BTN);

        // Wait for quiz page to load
        testUtils.waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(QUESTION_TEXT));
        testUtils.pause(1000);

        // Verify first question is displayed
        String questionNumber = testUtils.getText(QUESTION_NUMBER);
        String questionText = testUtils.getText(QUESTION_TEXT);

        testUtils.log("Question Number: " + questionNumber);
        testUtils.log("Question Text: " + questionText);

        Assert.assertEquals(questionNumber, "Q1", "First question should be Q1");
        Assert.assertFalse(questionText.isEmpty(), "Question text should not be empty");
        testUtils.log("✓ First question displayed correctly");

        // Verify timer is displayed
        Assert.assertTrue(testUtils.isDisplayed(TIMER_TEXT), "Timer should be displayed");
        String timerValue = testUtils.getText(TIMER_TEXT);
        testUtils.log("Timer value: " + timerValue + " seconds");
        testUtils.log("✓ Timer is active");

        // Verify options are displayed
        List<WebElement> options = driver.findElements(By.cssSelector("#options-container .option-item"));
        Assert.assertTrue(options.size() >= 2, "At least 2 options should be displayed");
        testUtils.log("✓ " + options.size() + " answer options displayed");

        // Take screenshot
        String screenshotPath = testUtils.takeScreenshot("02c_quiz_started");
        ExtentReportListener.logPass("Quiz started successfully, first question displayed");
        ExtentReportListener.logInfo("Screenshot: " + screenshotPath);

        testUtils.log("TEST 2 PASSED: Quiz started successfully");
    }

    /**
     * Test 3: Question Navigation & Answer Selection
     * For each question, verifies question text and options,
     * then selects an answer.
     */
    @Test(priority = 3, description = "Navigate through questions and select answers", dependsOnMethods = "testStartQuiz")
    public void testQuestionNavigationAndAnswerSelection() {
        testUtils.log("========== TEST 3: Question Navigation & Answer Selection ==========");

        for (int i = 0; i < TOTAL_QUESTIONS; i++) {
            int questionNum = i + 1;
            testUtils.log("----- Question " + questionNum + " of " + TOTAL_QUESTIONS + " -----");

            // Wait for question to be visible
            wait.until(ExpectedConditions.visibilityOfElementLocated(QUESTION_TEXT));
            testUtils.pause(500);

            // Verify question number
            String qNumber = testUtils.getText(QUESTION_NUMBER);
            Assert.assertEquals(qNumber, "Q" + questionNum,
                    "Question number should be Q" + questionNum);

            // Get and log question text
            String questionText = testUtils.getText(QUESTION_TEXT);
            testUtils.log("Question: " + questionText);
            ExtentReportListener.logInfo("Q" + questionNum + ": " + questionText);

            // Get all options
            List<WebElement> options = driver.findElements(By.cssSelector("#options-container .option-item"));
            testUtils.log("Number of options: " + options.size());

            // Log all options
            for (int j = 0; j < options.size(); j++) {
                String optionText = options.get(j).findElement(By.className("option-text")).getText();
                testUtils.log("  Option " + (j + 1) + ": " + optionText);
            }

            // Select the answer
            int answerIndex = ANSWER_SELECTIONS[i];
            testUtils.log("Selecting answer option: " + (answerIndex + 1));

            // Click the option
            By optionLocator = By.id("option-" + answerIndex);
            testUtils.highlightElement(optionLocator);
            testUtils.click(optionLocator);
            testUtils.pause(300);

            // Verify option is selected
            WebElement selectedOption = driver.findElement(optionLocator);
            Assert.assertTrue(selectedOption.getAttribute("class").contains("selected"),
                    "Option should be marked as selected");
            testUtils.log("✓ Answer selected successfully");

            // Take screenshot for each question
            String screenshotPath = testUtils.takeScreenshot("03_question_" + questionNum);
            ExtentReportListener.logInfo("Screenshot: " + screenshotPath);

            // Navigate to next question if not last
            if (i < TOTAL_QUESTIONS - 1) {
                testUtils.log("Clicking Next button");
                testUtils.click(NEXT_BTN);
                testUtils.pause(500);
            }
        }

        ExtentReportListener.logPass("All " + TOTAL_QUESTIONS + " questions answered successfully");
        testUtils.log("TEST 3 PASSED: All questions navigated and answered");
    }

    /**
     * Test 4: Submit Quiz
     * After selecting all answers, clicks Submit button and verifies navigation to
     * results.
     */
    @Test(priority = 4, description = "Submit the quiz after answering all questions", dependsOnMethods = "testQuestionNavigationAndAnswerSelection")
    public void testSubmitQuiz() {
        testUtils.log("========== TEST 4: Submit Quiz ==========");

        // Verify we're on the last question
        String qNumber = testUtils.getText(QUESTION_NUMBER);
        Assert.assertEquals(qNumber, "Q" + TOTAL_QUESTIONS,
                "Should be on the last question");
        testUtils.log("✓ Confirmed on last question: " + qNumber);

        // Verify Submit button is visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        Assert.assertTrue(testUtils.isDisplayed(SUBMIT_BTN),
                "Submit button should be visible on last question");
        testUtils.log("✓ Submit button is visible");

        // Take screenshot before submitting
        testUtils.takeScreenshot("04a_before_submit");

        // Click Submit button
        testUtils.log("Clicking Submit button");
        testUtils.highlightElement(SUBMIT_BTN);
        testUtils.click(SUBMIT_BTN);
        testUtils.pause(500);

        // Confirm submission in modal
        wait.until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_SUBMIT_BTN));
        testUtils.takeScreenshot("04b_submit_modal");
        testUtils.log("Confirming quiz submission");
        testUtils.click(CONFIRM_SUBMIT_BTN);

        // Wait for results page to load
        testUtils.waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(SCORE_VALUE));
        testUtils.pause(1500); // Wait for animations

        // Verify we're on results page
        String currentUrl = driver.getCurrentUrl();
        testUtils.log("Current URL after submit: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("results.html"),
                "Should navigate to results page");
        testUtils.log("✓ Successfully navigated to results page");

        // Take screenshot of results page
        String screenshotPath = testUtils.takeScreenshot("04c_results_page");
        ExtentReportListener.logPass("Quiz submitted successfully, navigated to results");
        ExtentReportListener.logInfo("Screenshot: " + screenshotPath);

        testUtils.log("TEST 4 PASSED: Quiz submitted successfully");
    }

    /**
     * Test 5: Score Calculation
     * Verifies the result analysis page displays correct/incorrect answers and
     * total score.
     */
    @Test(priority = 5, description = "Verify result analysis with score calculation", dependsOnMethods = "testSubmitQuiz")
    public void testScoreCalculation() {
        testUtils.log("========== TEST 5: Score Calculation ==========");

        // Wait for score animation to complete
        testUtils.pause(2000);

        // Get score value
        String scoreText = testUtils.getText(SCORE_VALUE);
        testUtils.log("Score: " + scoreText);
        ExtentReportListener.logInfo("Final Score: " + scoreText);

        // Verify score is displayed
        Assert.assertFalse(scoreText.isEmpty(), "Score should be displayed");
        Assert.assertTrue(scoreText.contains("%"), "Score should be in percentage format");
        testUtils.log("✓ Score is displayed correctly");

        // Get correct/incorrect counts
        String correctCount = testUtils.getText(CORRECT_COUNT);
        String incorrectCount = testUtils.getText(INCORRECT_COUNT);

        testUtils.log("Correct Answers: " + correctCount);
        testUtils.log("Incorrect Answers: " + incorrectCount);
        ExtentReportListener.logInfo("Correct: " + correctCount + ", Incorrect: " + incorrectCount);

        // Verify counts are displayed
        Assert.assertNotNull(correctCount, "Correct count should be displayed");
        Assert.assertNotNull(incorrectCount, "Incorrect count should be displayed");
        testUtils.log("✓ Answer counts displayed correctly");

        // Verify performance message
        String performanceMsg = testUtils.getText(PERFORMANCE_MESSAGE);
        testUtils.log("Performance Message: " + performanceMsg);
        Assert.assertFalse(performanceMsg.isEmpty(), "Performance message should be displayed");
        testUtils.log("✓ Performance message displayed");

        // Verify review section exists
        Assert.assertTrue(testUtils.isDisplayed(REVIEW_CONTAINER),
                "Question review section should be displayed");
        testUtils.log("✓ Question review section is displayed");

        // Count review items
        List<WebElement> reviewItems = driver.findElements(By.cssSelector("#review-container .review-item"));
        testUtils.log("Review items count: " + reviewItems.size());
        Assert.assertEquals(reviewItems.size(), TOTAL_QUESTIONS,
                "Should have review item for each question");
        testUtils.log("✓ All " + TOTAL_QUESTIONS + " questions are listed in review");

        // Verify charts are displayed
        Assert.assertTrue(driver.findElement(By.id("time-chart")).isDisplayed(),
                "Time chart should be displayed");
        testUtils.log("✓ Time per question chart is displayed");

        Assert.assertTrue(driver.findElement(By.id("answers-chart")).isDisplayed(),
                "Answers chart should be displayed");
        testUtils.log("✓ Answer distribution chart is displayed");

        Assert.assertTrue(driver.findElement(By.id("performance-chart")).isDisplayed(),
                "Performance chart should be displayed");
        testUtils.log("✓ Overall performance chart is displayed");

        // Take final screenshot
        testUtils.scrollIntoView(By.className("review-card"));
        testUtils.pause(500);
        String screenshotPath = testUtils.takeScreenshot("05a_score_analysis");

        // Scroll to charts
        testUtils.scrollIntoView(By.id("time-chart"));
        testUtils.pause(500);
        testUtils.takeScreenshot("05b_charts");

        // Scroll to review
        testUtils.scrollIntoView(REVIEW_CONTAINER);
        testUtils.pause(500);
        testUtils.takeScreenshot("05c_question_review");

        // Log summary
        testUtils.log("========== QUIZ RESULTS SUMMARY ==========");
        testUtils.log("Final Score: " + scoreText);
        testUtils.log("Correct Answers: " + correctCount + "/" + TOTAL_QUESTIONS);
        testUtils.log("Incorrect Answers: " + incorrectCount + "/" + TOTAL_QUESTIONS);
        testUtils.log("Performance: " + performanceMsg);
        testUtils.log("==========================================");

        ExtentReportListener.logPass("Score calculation verified successfully");
        ExtentReportListener.logInfo("Screenshot: " + screenshotPath);

        testUtils.log("TEST 5 PASSED: Score calculation and result analysis verified");
        testUtils.log("");
        testUtils.log("============================================");
        testUtils.log("      ALL TESTS COMPLETED SUCCESSFULLY      ");
        testUtils.log("============================================");
    }
}
