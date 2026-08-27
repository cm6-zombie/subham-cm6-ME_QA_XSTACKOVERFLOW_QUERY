package demo;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.time.Duration;           //newly added


import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;      //newly added


import java.util.logging.Level;
import io.github.bonigarcia.wdm.WebDriverManager;

public class TestCases {
    ChromeDriver driver;
    WebDriverWait wait;   //newly added

    public TestCases() {
        System.out.println("Constructor: TestCases");

        WebDriverManager.chromedriver().timeout(30).setup();
        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        // Set log level and type
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);

        // Set path for log file
        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "chromedriver.log");

        driver = new ChromeDriver(options);

        // Set browser to maximize and wait
        driver.manage().window().maximize();
        //driver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));  //newly added

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));   //newly added

    }

    public void endTest() {
        System.out.println("End Test: TestCases");
        driver.close();
        driver.quit();

    }

    // TODO: Write Test Cases Here

    //  public void testCase01(){
    //  System.out.println("Start Test case: testCase01");
    //  driver.get("https:www.google.com");
    //  System.out.println("end Test case: testCase02");
    //  }

    // -----------------------------------------------------------------
    // Helper: click an element via JS executor (avoids "element click
    // intercepted" issues caused by overlapping/duplicated elements)
    // -----------------------------------------------------------------
    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

     // ADD IT HERE
    private void waitForStackOverflowPage(String expectedUrlPart) {

        WebDriverWait navigationWait =
                new WebDriverWait(driver, Duration.ofSeconds(20));

        navigationWait.until(d ->
                d.getCurrentUrl().contains(expectedUrlPart)
                        || d.getCurrentUrl().contains("/nocaptcha")
        );

        if (driver.getCurrentUrl().contains("/nocaptcha")) {

            System.out.println(
                    "Stack Overflow verification detected."
            );

            System.out.println(
                    "Please complete the verification manually in Chrome."
            );

            WebDriverWait captchaWait =
                    new WebDriverWait(driver, Duration.ofMinutes(2));

            captchaWait.until(d ->
                    d.getCurrentUrl().contains(expectedUrlPart)
            );

            System.out.println(
                    "Verification completed. Continuing test..."
            );
        }
    }
 
    // ===================================================================
    // TestCase01: Verify Stack Overflow Homepage URL
    // ===================================================================
    public void testCase01() {
    System.out.println("Start Test case: testCase01");

    // Navigate to Stack Overflow
    driver.get("https://stackoverflow.com/");

    // Wait until Stack Overflow page is loaded
    wait.until(ExpectedConditions.urlContains("stackoverflow"));

    String currentUrl = driver.getCurrentUrl();

    System.out.println("Current URL: " + currentUrl);

    // Verify URL contains stackoverflow
    if (currentUrl.contains("stackoverflow")) {
        System.out.println("PASS: URL contains 'stackoverflow'");
    } else {
        System.out.println("FAIL: URL does not contain 'stackoverflow'");
    }

    System.out.println("End Test case: testCase01");
}
 
    // ===================================================================
    // TestCase02: Search for a Specific Topic and Verify Results - new version 1.3
    // ===================================================================
    public void testCase02() {
    System.out.println("Start Test case: testCase02");

    driver.get("https://stackoverflow.com/");

    String searchTerm = "Python list comprehension";

    try {

        // Locate the search box
        WebElement searchBox = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.name("q")
                )
        );

        // Enter search query
        searchBox.clear();
        searchBox.sendKeys(searchTerm);

        // Submit search
        searchBox.submit();

        // Wait for either search page or Stack Overflow verification page
        wait.until(d ->
                d.getCurrentUrl().contains("/search")
                        || d.getCurrentUrl().contains("/nocaptcha")
        );

        String currentUrl = driver.getCurrentUrl();

        System.out.println("Current URL after search: " + currentUrl);

        // Stack Overflow anti-bot verification
        if (currentUrl.contains("/nocaptcha")) {

            System.out.println(
                    "Stack Overflow verification detected."
            );

            System.out.println(
                    "Please complete the verification manually in Chrome."
            );

            // Give user up to 2 minutes to complete verification
            WebDriverWait captchaWait =
                    new WebDriverWait(driver, Duration.ofMinutes(2));

            captchaWait.until(d ->
                    d.getCurrentUrl().contains("/search")
            );

            System.out.println(
                    "Verification completed. Continuing test..."
            );
        }

        // Confirm search page
        wait.until(
                ExpectedConditions.urlContains("/search")
        );

        System.out.println(
                "Search page URL: " + driver.getCurrentUrl()
        );

        // Find search results
        List<WebElement> results = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector(".s-post-summary")
                )
        );

        System.out.println(
                "Number of results found: " + results.size()
        );

        if (!results.isEmpty()) {

            System.out.println(
                    "PASS: Search results displayed for '"
                            + searchTerm + "'"
            );

            // Display some result titles
            List<WebElement> titles =
                    driver.findElements(
                            By.cssSelector(
                                    ".s-post-summary--content-title a.s-link"
                            )
                    );

            int count = Math.min(titles.size(), 5);

            for (int i = 0; i < count; i++) {

                System.out.println(
                        "Result " + (i + 1)
                                + ": "
                                + titles.get(i).getText()
                );
            }

        } else {

            System.out.println(
                    "FAIL: No search results displayed."
            );
        }

    } catch (Exception e) {

        System.out.println(
                "FAIL: TestCase02 failed: "
                        + e.getMessage()
        );
    }

    System.out.println("End Test case: testCase02");
}

// ===================================================================
// TestCase03: Verify Tag Filtering Functionality - new version 1.1
// ===================================================================
public void testCase03() {

    System.out.println("Start Test case: testCase03");

    try {

        // Step 1: Open Stack Overflow
        driver.get("https://stackoverflow.com/");

        wait.until(
                ExpectedConditions.urlContains("stackoverflow")
        );

        // Step 2: Click Tags from left navigation
        WebElement tagsLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a[href='/tags']")
                )
        );

        jsClick(tagsLink);

        // Wait for Tags page
        waitForStackOverflowPage("/tags");

        System.out.println(
                "Tags page opened: " + driver.getCurrentUrl()
        );

        // Step 3: Find tag search/filter field
        WebElement tagSearchBox = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath(
                                "//input[@placeholder='Filter by tag name']"
                        )
                )
        );

        // Search javascript tag
        tagSearchBox.clear();
        tagSearchBox.sendKeys("javascript");

        // Step 4: Wait for javascript tag
        WebElement javascriptTag = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='/questions/tagged/javascript']"
                        )
                )
        );

        System.out.println(
                "Javascript tag found: "
                        + javascriptTag.getText()
        );

        // Click javascript tag
        jsClick(javascriptTag);

        // Wait for javascript tagged questions page
        waitForStackOverflowPage(
                "/questions/tagged/javascript"
        );

        System.out.println(
                "Javascript questions page: "
                        + driver.getCurrentUrl()
        );

        // Step 5: Get all displayed questions
        List<WebElement> questions = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector(".s-post-summary")
                )
        );

        System.out.println(
                "Number of questions displayed: "
                        + questions.size()
        );

        // Step 6: Verify every question contains javascript tag
        boolean allQuestionsHaveJavaScriptTag = true;

        for (WebElement question : questions) {

            List<WebElement> tags =
                    question.findElements(
                            By.cssSelector("a.post-tag")
                    );

            boolean javascriptFound = false;

            for (WebElement tag : tags) {

                if (tag.getText()
                        .trim()
                        .equalsIgnoreCase("javascript")) {

                    javascriptFound = true;
                    break;
                }
            }

            if (!javascriptFound) {

                allQuestionsHaveJavaScriptTag = false;
                break;
            }
        }

        // Final verification
        if (allQuestionsHaveJavaScriptTag
                && !questions.isEmpty()) {

            System.out.println(
                    "PASS: All displayed questions "
                            + "are tagged with 'javascript'"
            );

        } else {

            System.out.println(
                    "FAIL: Some displayed questions "
                            + "do not contain the 'javascript' tag"
            );
        }

    } catch (Exception e) {

        System.out.println(
                "FAIL: TestCase03 failed: "
                        + e.getMessage()
        );
    }

    System.out.println(
            "End Test case: testCase03"
    );
}

// ===================================================================
// TestCase04: Verify Sorting by "Score" on Query Page - new version 1.1
// ===================================================================
public void testCase04() {

    System.out.println("Start Test case: testCase04");

    try {

        // Step 1: Navigate to Questions page
        driver.get(
                "https://stackoverflow.com/questions"
        );

        waitForStackOverflowPage("/questions");

        System.out.println(
                "Questions page opened: "
                        + driver.getCurrentUrl()
        );

        // Step 2: Click More dropdown
        WebElement moreButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "button[data-se-uql-target='toggleMoreButton']"
                        )
                )
        );

        moreButton.click();

        System.out.println(
                "More sorting options opened"
        );

        // Step 3: Click Score
        WebElement scoreOption = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='/questions?tab=Votes']"
                        )
                )
        );

        scoreOption.click();

        // Wait for Score sorted page
        waitForStackOverflowPage("tab=Votes");

        System.out.println(
                "Score sorting selected: "
                        + driver.getCurrentUrl()
        );

        // Step 4: Get all displayed questions
        List<WebElement> questions = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector(".s-post-summary")
                )
        );

        // Store scores
        List<Integer> scores =
                new java.util.ArrayList<>();

        // Step 5: Extract score from each question
        for (WebElement question : questions) {

            List<WebElement> scoreElements =
                    question.findElements(
                            By.cssSelector(
                                    ".s-post-summary--stats-item"
                                            + "[title^='Score of ']"
                            )
                    );

            if (!scoreElements.isEmpty()) {

                String scoreTitle =
                        scoreElements
                                .get(0)
                                .getAttribute("title");

                // Example:
                // "Score of 245"
                String scoreText =
                        scoreTitle
                                .replace("Score of ", "")
                                .replace(",", "")
                                .trim();

                try {

                    int score =
                            Integer.parseInt(scoreText);

                    scores.add(score);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Could not parse score: "
                                    + scoreText
                    );
                }
            }
        }

        System.out.println(
                "Scores found: " + scores
        );

        // Step 6: Verify descending order
        boolean descending = true;

        for (int i = 0;
             i < scores.size() - 1;
             i++) {

            if (scores.get(i)
                    < scores.get(i + 1)) {

                descending = false;
                break;
            }
        }

        // Final result
        if (descending && !scores.isEmpty()) {

            System.out.println(
                    "PASS: Questions are sorted "
                            + "by Score in descending order"
            );

            System.out.println(
                    "Highest score displayed first: "
                            + scores.get(0)
            );

        } else {

            System.out.println(
                    "FAIL: Questions are not sorted "
                            + "by Score in descending order"
            );
        }

    } catch (Exception e) {

        System.out.println(
                "FAIL: TestCase04 failed: "
                        + e.getMessage()
        );
    }

    System.out.println(
            "End Test case: testCase04"
    );
}
}
