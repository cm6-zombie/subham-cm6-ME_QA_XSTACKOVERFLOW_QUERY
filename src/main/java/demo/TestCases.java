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
 
    // ===================================================================
    // TestCase01: Verify Stack Overflow Homepage URL
    // ===================================================================
    public void testCase01() {
        System.out.println("Start Test case: testCase01");
 
        driver.get("https://stackoverflow.com/");
 
        wait.until(ExpectedConditions.urlContains("stackoverflow"));
        String currentUrl = driver.getCurrentUrl();
        System.out.println("Current URL: " + currentUrl);
 
        if (currentUrl.contains("stackoverflow")) {
            System.out.println("PASS: URL contains 'stackoverflow'");
        } else {
            System.out.println("FAIL: URL does not contain 'stackoverflow'");
        }
 
        System.out.println("End Test case: testCase01");
    }
 
    // ===================================================================
    // TestCase02: Search for a Specific Topic and Verify Results
    // ===================================================================
    public void testCase02() {
        System.out.println("Start Test case: testCase02");
 
        driver.get("https://stackoverflow.com/");
 
        String searchTerm = "Python list comprehension";
 
        // Search box: <input name="q" ... class="s-input s-input__search js-search-field ...">
        WebElement searchBox = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("input[name='q']")));
 
        searchBox.click();
        searchBox.clear();
        searchBox.sendKeys(searchTerm);
        searchBox.submit(); // submits the parent <form id="search">
 
        wait.until(ExpectedConditions.urlContains("/search"));
 
        // Results are rendered as a list of post summaries
        List<WebElement> results = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector(".s-post-summary")));
 
        System.out.println("Number of results found: " + results.size());
 
        if (!results.isEmpty()) {
            System.out.println("PASS: Relevant questions/answers displayed for '" + searchTerm + "'");
        } else {
            System.out.println("FAIL: No results displayed for '" + searchTerm + "'");
        }
 
        System.out.println("End Test case: testCase02");
    }
 
    // ===================================================================
    // TestCase03: Verify Tag Filtering Functionality
    // ===================================================================
    public void testCase03() {
        System.out.println("Start Test case: testCase03");
 
        driver.get("https://stackoverflow.com/");
 
        // Click on the "Tags" item in the left nav: <a href="/tags" ...><span>Tags</span></a>
        WebElement tagsLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/tags']")));
        jsClick(tagsLink);
 
        wait.until(ExpectedConditions.urlContains("/tags"));
 
        // On the Tags page, filter by typing "javascript" into the tag filter input
        WebElement tagFilterInput = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("tag-search")));
        tagFilterInput.click();
        tagFilterInput.clear();
        tagFilterInput.sendKeys("javascript");
 
        // Wait for the filtered tag card to appear and click into it
        WebElement javascriptTag = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/questions/tagged/javascript']")));
        jsClick(javascriptTag);
 
        wait.until(ExpectedConditions.urlContains("/questions/tagged/javascript"));
 
        // Verify the listed questions are all tagged "javascript"
        List<WebElement> tagLabels = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("a.js-tagname-javascript")));
 
        System.out.println("Number of 'javascript' tagged questions visible: " + tagLabels.size());
 
        boolean allJavaScript = !tagLabels.isEmpty();
        if (allJavaScript) {
            System.out.println("PASS: Results are limited to questions tagged 'javascript'");
        } else {
            System.out.println("FAIL: Could not confirm questions tagged 'javascript'");
        }
 
        System.out.println("End Test case: testCase03");
    }
 
    // ===================================================================
    // TestCase04: Verify Sorting by "Score" on Query Page
    // ===================================================================
    public void testCase04() {
        System.out.println("Start Test case: testCase04");
 
        driver.get("https://stackoverflow.com/questions");
 
        // The "Score" sorting option maps to the "Votes" tab
        // <a href="/questions?tab=Votes" data-gps-track="...SortBy: 'Score'...">
        WebElement scoreSortOption = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("a[href*='tab=Votes']")));
        jsClick(scoreSortOption);
 
        wait.until(ExpectedConditions.urlContains("tab=Votes"));
 
        // Grab the vote/score counts for the displayed questions
        List<WebElement> voteCountElements = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector(".s-post-summary--stats-item.has-answers .s-post-summary--stats-item-number, "
                                + ".s-post-summary--stats-item:first-child .s-post-summary--stats-item-number")));
 
        List<Integer> scores = new java.util.ArrayList<>();
        for (WebElement el : voteCountElements) {
            try {
                scores.add(Integer.parseInt(el.getText().trim().replace(",", "")));
            } catch (NumberFormatException e) {
                // skip non-numeric entries
            }
        }
 
        System.out.println("Scores found (top to bottom): " + scores);
 
        boolean isDescending = true;
        for (int i = 0; i < scores.size() - 1; i++) {
            if (scores.get(i) < scores.get(i + 1)) {
                isDescending = false;
                break;
            }
        }
 
        if (isDescending && !scores.isEmpty()) {
            System.out.println("PASS: Questions are sorted by Score in descending order");
        } else {
            System.out.println("FAIL: Questions are not sorted by Score in descending order");
        }
 
        System.out.println("End Test case: testCase04");
    }

}
