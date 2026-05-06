package org.example.factory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.time.Duration;

public class BrowserFactory {

    /* Default timeout applied to implicit waits (seconds) */
    private static final int DEFAULT_IMPLICIT_WAIT = 10;

    public static WebDriver createDriver(String browserName) {

        WebDriver driver;
        String browser = (browserName == null) ? "chrome" : browserName.toLowerCase().trim();

        if (browser.equals("chrome")) {
            System.out.println("[BrowserFactory] Launching Chrome...");
            ChromeOptions chromeOptions = new ChromeOptions();
            chromeOptions.addArguments("--start-maximized");
            chromeOptions.addArguments("--disable-notifications");
            driver = new ChromeDriver(chromeOptions);

        } else if (browser.equals("edge")) {
            System.out.println("[BrowserFactory] Launching Edge...");
            EdgeOptions edgeOptions = new EdgeOptions();
            edgeOptions.addArguments("--start-maximized");
            edgeOptions.addArguments("--disable-notifications");
            driver = new EdgeDriver(edgeOptions);

        } else {
            throw new IllegalArgumentException(
                    "[BrowserFactory] Unsupported browser: '" + browserName
                            + "'. Use chrome or edge.");
        }

        // Apply global implicit wait
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(DEFAULT_IMPLICIT_WAIT));

        System.out.println("[BrowserFactory] " + browser.toUpperCase() + " launched successfully.");
        return driver;
    }
    public static void quitDriver(WebDriver driver) {
        if (driver != null) {
            try {
                driver.quit();
                System.out.println("[BrowserFactory] Browser closed.");
            } catch (Exception e) {
                System.err.println("[BrowserFactory] Error closing browser: " + e.getMessage());
            }
        }
    }
}