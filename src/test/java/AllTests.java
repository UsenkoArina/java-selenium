import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import data.DataProviderClass;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;
import pages.ResultsPage;

import utils.ConfigReader;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AllTests extends DataProviderClass {
    private WebDriver driver;
    private static ExtentReports report;
    private ConfigReader configReader;

    // Initializing ExtentReports before running tests
    @BeforeClass
    public static void initialiseReporter() {
        String reporterPath = "src" + File.separator + "main" + File.separator + "resources" + File.separator + "reports" + File.separator + "AllTestsReport.html";
        report = new ExtentReports();
        ExtentSparkReporter spark = new ExtentSparkReporter(reporterPath);
        spark.config().setReportName("Combined Test Report");
        report.setSystemInfo("Project", "Exam");
        report.setSystemInfo("OS", "Windows");
        report.setSystemInfo("Author", "Arina Usenko");
        report.attachReporter(spark);
    }

    @AfterClass
    public static void createReport() {
        report.flush();
    }

    @BeforeMethod
    public void setUpDriver() {
        configReader = new ConfigReader();
        System.setProperty("webdriver.chrome.driver", configReader.getProperty("chrome_driver_path"));
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }

    @AfterMethod
    public void closeDriver() {
        if (driver != null) {
            driver.close();
            driver.quit();
        }
    }

    public void getUrl(String url) {
        driver.get(url);
    }

    @Test(groups = {"Smoke"})
    public void test1() {
        ExtentTest testReporter = report.createTest("Test number 1. Smoke test. Open Web Page And Product Search Test");
        getUrl(configReader.getProperty("petstore_url")); // Loading the URL from config
//        driver.get("https://petstore.octoperf.com");

        try {
            WebElement enterStoreButton = driver.findElement(By.linkText("Enter the Store"));
            enterStoreButton.click();

            WebElement inputField = driver.findElement(By.name("keyword"));
            inputField.sendKeys("Angelfish");

            WebElement searchButton = driver.findElement(By.name("searchProducts"));
            searchButton.click();

            ResultsPage resultsPage = new ResultsPage(driver);
            Assert.assertTrue(resultsPage.isInitialized());

            if (resultsPage.getProductId().equals("FI-SW-01")) {
                testReporter.log(Status.PASS, "Found product with id 'FI-SW-01'");
            } else {
                testReporter.log(Status.FAIL, "Didn't find product with id 'FI-SW-01'");
            }
            addScreenshotToReport(Status.INFO, testReporter, "Product Search Complete");
        } catch (Exception e) {
            testReporter.log(Status.FAIL, "An error occurred: " + e.getMessage());
        }
    }

    @Test(groups = {"Regression"})
    public void test2() throws IOException {
        ExtentTest testReporter = report.createTest("Test number 2. Regression test. Select Experience in Years Test");

        driver.get("https://www.globalsqa.com/samplepagetest/");

        try {
            WebElement consentButton = driver.findElement(By.xpath("//p[@class='fc-button-label' and text()='Consent']"));
            consentButton.click();
        } catch (Exception e) {
            testReporter.log(Status.INFO, "Button 'Consent' not found.");
        }

        try {
            WebElement experienceDropdown = driver.findElement(By.id("g2599-experienceinyears"));
            Select selectExperience = new Select(experienceDropdown);
            selectExperience.selectByVisibleText("5-7");

            String selectedOption = selectExperience.getFirstSelectedOption().getText();
            if ("5-7".equals(selectedOption)) {
                testReporter.log(Status.PASS, "Experience selection completed successfully: 5-7 years selected.");
            } else {
                testReporter.log(Status.FAIL, "Failed to select the correct experience range.");
            }
            addScreenshotToReport(Status.INFO, testReporter, "Experience Selection");
        } catch (Exception e) {
            testReporter.log(Status.FAIL, "An error occurred: " + e.getMessage());
        }
    }

    @Test
    public void test3() {
        ExtentTest testReporter = report.createTest("Test number 3. Test Fish Category Items");

        driver.get("https://petstore.octoperf.com/actions/Catalog.action");

        try {
            WebElement fishButton = driver.findElement(By.xpath("//img[contains(@src, 'fish_icon.gif')]"));
            fishButton.click();

            List<WebElement> fishNames = driver.findElements(By.xpath("//tr/td[2]"));
            SoftAssert softAssert = new SoftAssert();

            for (WebElement fishNameElement : fishNames) {
                String fishName = fishNameElement.getText();
                testReporter.log(Status.INFO, "Fish name found: " + fishName);
                softAssert.assertFalse(fishName.isEmpty(), "Fish name should not be empty.");
            }
            softAssert.assertAll();
            addScreenshotToReport(Status.INFO, testReporter, "Fish Category Items");
        } catch (Exception e) {
            testReporter.log(Status.FAIL, "An error occurred: " + e.getMessage());
        }
    }

    @Test(dataProvider = "userData")
    public void test4(String name, String email) {
        ExtentTest testReporter = report.createTest("Test number 4. Testing a form using data from a DataProviderClass. Test with name: " + name + " and email: " + email);

        driver.get("https://www.globalsqa.com/samplepagetest/");

        try {
            WebElement consentButton = driver.findElement(By.xpath("//p[@class='fc-button-label' and text()='Consent']"));
            consentButton.click();
            testReporter.log(Status.INFO, "Clicked 'Consent' button");
        } catch (Exception e) {
            testReporter.log(Status.WARNING, "Button 'Consent' not found.");
        }

        try {
            WebElement nameField = driver.findElement(By.id("g2599-name"));
            WebElement emailField = driver.findElement(By.id("g2599-email"));

            nameField.sendKeys(name);
            emailField.sendKeys(email);

            addScreenshotToReport(Status.INFO, testReporter, "Filled fields");

            nameField.clear();
            emailField.clear();

            addScreenshotToReport(Status.INFO, testReporter, "Cleared fields");
        } catch (Exception e) {
            testReporter.log(Status.FAIL, "An error occurred: " + e.getMessage());
        }
    }

    @Test
    public void test5() throws IOException {
        ExtentTest testReporter = report.createTest("Test number 5. Search test ");

        driver.get("https://www.globalsqa.com/demo-site/auto-complete/");

        try {
            WebElement consentButton = driver.findElement(By.xpath("//p[@class='fc-button-label' and text()='Consent']"));
            consentButton.click();
        } catch (Exception e) {
            testReporter.log(Status.INFO, "Button 'Consent' not found.");
        }

        try {
            driver.switchTo().frame(driver.findElement(By.cssSelector("iframe.demo-frame")));

            WebDriverWait wait = new WebDriverWait(driver, 3);
            WebElement inputField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search")));
            inputField.sendKeys("and");

            WebElement dropdownOption = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//ul[contains(@class, 'ui-autocomplete')]//li[.='anders andersson']")));
            dropdownOption.click();

            driver.switchTo().defaultContent();
            addScreenshotToReport(Status.INFO, testReporter, "Auto-Complete Functionality Completed");
        } catch (Exception e) {
            testReporter.log(Status.FAIL, "An error occurred: " + e.getMessage());
        }
    }

    // Method for adding screenshots to reports
    public void addScreenshotToReport(Status status, ExtentTest reporter, String message) {
        String base64ScreenShot = "data:image/png;base64," + ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        reporter.log(status, message, MediaEntityBuilder.createScreenCaptureFromBase64String(base64ScreenShot).build());
    }
}
