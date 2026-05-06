package org.example.helpers;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.time.Duration;

public class SeleniumHelper {

    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;

    private static final String SCREENSHOT_DIR = "screenshots" + File.separator;

    // Constructor
    public SeleniumHelper(WebDriver driver, int waitSeconds) {
        this.driver  = driver;
        this.wait    = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
        this.actions = new Actions(driver);
    }

    // ✅ NAVIGATION METHODS

    public void navigateTo(String url) {
        driver.navigate().to(url);
        System.out.println("[INFO] Navigated to: " + url);
    }

    public void navigateBack() {
        driver.navigate().back();
        System.out.println("[INFO] Navigated BACK. URL: " + driver.getCurrentUrl());
    }

    public void navigateForward() {
        driver.navigate().forward();
        System.out.println("[INFO] Navigated FORWARD. URL: " + driver.getCurrentUrl());
    }

    public void refreshPage() {
        driver.navigate().refresh();
        System.out.println("[INFO] Page REFRESHED. URL: " + driver.getCurrentUrl());
    }

    // ✅ WAIT METHODS

    public WebElement waitForVisible(By locator) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        System.out.println("[INFO] Element visible: " + locator);
        return element;
    }

    public WebElement waitForClickable(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        System.out.println("[INFO] Element clickable: " + locator);
        return element;
    }

    public void waitForUrlContains(String partialUrl) {
        wait.until(ExpectedConditions.urlContains(partialUrl));
        System.out.println("[INFO] URL contains: " + partialUrl);
    }

    public void waitForTitleContains(String partialTitle) {
        wait.until(ExpectedConditions.titleContains(partialTitle));
        System.out.println("[INFO] Title contains: " + partialTitle);
    }

    // ✅ ELEMENT INTERACTION METHODS

    public void typeText(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        System.out.println("[INFO] Typed '" + text + "' into: " + locator);
    }

    public void clickElement(By locator) {
        waitForClickable(locator).click();
        System.out.println("[INFO] Clicked: " + locator);
    }

    public void selectDropdownByText(By locator, String visibleText) {
        WebElement element = waitForVisible(locator);
        new Select(element).selectByVisibleText(visibleText);
        System.out.println("[INFO] Selected '" + visibleText + "' from: " + locator);
    }

    public boolean dismissPopupIfPresent(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
            System.out.println("[INFO] Popup dismissed: " + locator);
            return true;
        } catch (TimeoutException e) {
            System.out.println("[INFO] No popup found — continuing.");
            return false;
        }
    }

    // ✅ MOUSE ACTION METHODS

    public void hoverAndClick(By locator) {
        WebElement element = waitForClickable(locator);
        actions.moveToElement(element)
                .pause(Duration.ofMillis(400))
                .click()
                .perform();
        System.out.println("[INFO] Hover + Click on: " + locator);
    }

    public void scrollToAndClick(By locator) {
        WebElement element = waitForClickable(locator);
        actions.scrollToElement(element)
                .pause(Duration.ofMillis(300))
                .click(element)
                .perform();
        System.out.println("[INFO] Scroll + Click on: " + locator);
    }

    // ✅ SCREENSHOT METHOD

    public File takeScreenshot(String fileName) {
        File srcFile  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        File destFile = new File(SCREENSHOT_DIR + fileName);
        destFile.getParentFile().mkdirs();
        srcFile.renameTo(destFile);
        System.out.println("[INFO] Screenshot saved: " + destFile.getPath());
        return destFile;
    }
}