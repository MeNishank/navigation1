import org.example.factory.BrowserFactory;
import org.example.helpers.SeleniumHelper;
import org.example.utils.ExcelUtility;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;

public class OrangeHRMContactTest {

    private WebDriver driver;
    private SeleniumHelper helper;

    private static final String EXCEL_PATH   = "testdata" + File.separator + "ContactFormData.xlsx";
    private static final String SHEET_NAME   = "Sheet1";
    private static final String BASE_URL     = "https://www.orangehrm.com/";
    private static final int    WAIT_SECONDS = 20;
    private static final int    ROW_INDEX    = 0;

    // SETUP — Runs once before all tests
    @BeforeClass
    public void setUp() throws IOException {
        String browser = ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Browser");
        if (browser.isEmpty()) browser = "chrome";

        driver = BrowserFactory.createDriver(browser);
        helper = new SeleniumHelper(driver, WAIT_SECONDS);

        System.out.println("=== TEST SUITE START ===");
    }

    // AFTER EACH TEST — Write Pass/Fail/Skipped result to Excel
    @AfterMethod
    public void writeResult(ITestResult result) throws IOException {
        String status;
        switch (result.getStatus()) {
            case ITestResult.SUCCESS: status = "Pass";    break;
            case ITestResult.FAILURE: status = "Fail";    break;
            case ITestResult.SKIP:    status = "Skipped"; break;
            default:                  status = "Unknown";
        }
        ExcelUtility.writeCellData(EXCEL_PATH, SHEET_NAME, ROW_INDEX,
                result.getMethod().getMethodName(), status);
    }

    // TEST 1 — Google Search
    @Test(priority = 1)
    public void testGoogleSearch() throws InterruptedException {
        helper.navigateTo("https://www.google.com");

        WebElement searchBox = helper.waitForClickable(By.name("q"));
        searchBox.sendKeys("Orange HRM demo" + Keys.ENTER);
        System.out.println(">>> SOLVE CAPTCHA — 50 seconds <<<");
        Thread.sleep(50000);

        helper.waitForTitleContains("Orange HRM");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("orange hrm"));
        System.out.println("[PASS] Google Search");
    }

    // TEST 2 — Navigate Back
    @Test(priority = 2)
    public void testNavigateBack() {
        helper.navigateBack();
        helper.waitForUrlContains("google.com");
        Assert.assertTrue(driver.getCurrentUrl().contains("google.com"));
        System.out.println("[PASS] Navigate Back");
    }

    // TEST 3 — Navigate Forward
    @Test(priority = 3)
    public void testNavigateForward() {
        helper.navigateForward();
        helper.waitForTitleContains("Orange HRM");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("orange hrm"));
        System.out.println("[PASS] Navigate Forward");
    }

    // TEST 4 — Navigate to OrangeHRM + Dismiss Cookie Popup
    @Test(priority = 4)
    public void testNavigateToOrangeHRM() {
        helper.navigateTo(BASE_URL);
        helper.dismissPopupIfPresent(By.xpath("//button[text()='Allow all']"));
        Assert.assertTrue(driver.getCurrentUrl().contains("orangehrm"));
        System.out.println("[PASS] Navigate to OrangeHRM");
    }

    // TEST 5 — Click Contact Sales (Hover + Click)
    @Test(priority = 5)
    public void testClickContactSales() {
        By contactSales = By.xpath(
                "//ul[contains(@class,'navbar-nav')]/li/a/button[normalize-space()='Contact Sales']"
        );
        helper.hoverAndClick(contactSales);
        helper.waitForVisible(By.id("Form_getForm_FullName"));
        System.out.println("[PASS] Contact Sales form visible");
    }

    // TEST 6 — Fill Contact Form — reads each field directly from Excel
    @Test(priority = 6)
    public void testFillContactForm() throws IOException {
        helper.typeText(By.id("Form_getForm_FullName"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "FullName"));
        helper.typeText(By.id("Form_getForm_Email"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Email"));
        helper.typeText(By.id("Form_getForm_Contact"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Contact"));
        helper.typeText(By.id("Form_getForm_JobTitle"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "JobTitle"));
        helper.typeText(By.id("Form_getForm_CompanyName"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Company"));

        helper.selectDropdownByText(By.id("Form_getForm_Country"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Country"));
        helper.selectDropdownByText(By.id("Form_getForm_NoOfEmployees"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Employees"));

        System.out.println("[PASS] Form filled — Message field left empty");
    }

    // TEST 7 — Manual CAPTCHA + First Submit (no message)
    @Test(priority = 7)
    public void testFirstSubmitWithoutMessage() throws InterruptedException {
        System.out.println(">>> SOLVE CAPTCHA — 50 seconds <<<");
        Thread.sleep(50000);

        helper.scrollToAndClick(By.id("Form_getForm_action_submitForm"));
        System.out.println("[PASS] First submit clicked");
    }

    //  TEST 8 — Take Screenshot
    @Test(priority = 8)
    public void testTakeScreenshot() {
        File screenshot = helper.takeScreenshot("contact_form_first_submit1.png");
        Assert.assertTrue(screenshot.exists());
        System.out.println("[PASS] Screenshot saved: " + screenshot.getPath());
    }

    // TEST 9 — Enter Message + Second Submit
    @Test(priority = 9)
    public void testSecondSubmitWithMessage() throws IOException {
        helper.typeText(By.id("Form_getForm_Comment"),
                ExcelUtility.readCell(EXCEL_PATH, SHEET_NAME, ROW_INDEX, "Comment"));

        helper.scrollToAndClick(By.id("Form_getForm_action_submitForm"));
        System.out.println("[PASS] Second submit clicked with message");
    }

    // TEST 10 — Refresh Page
    @Test(priority = 10)
    public void testRefreshPage() {
        helper.refreshPage();
        helper.waitForUrlContains("orangehrm");
        Assert.assertTrue(driver.getCurrentUrl().contains("orangehrm"));
        System.out.println("[PASS] Page refreshed");
    }

    // Close browser after all tests
    @AfterClass
    public void tearDown() {
        BrowserFactory.quitDriver(driver);
        System.out.println("=== TEST SUITE END ===");
    }
}