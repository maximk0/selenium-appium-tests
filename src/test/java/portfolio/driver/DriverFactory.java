package portfolio.driver;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import portfolio.config.Config;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;

public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver web() {
        boolean headless = Config.flag("web.headless");
        WebDriver driver;
        // Selenium Manager resolves the browser driver automatically.
        switch (Config.get("web.browser").toLowerCase(Locale.ROOT)) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--window-size=1280,900");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                driver = new ChromeDriver(options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException("Supported browsers: chrome, firefox");
        }
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }

    public static AndroidDriver android() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setDeviceName(Config.get("mobile.deviceName"))
                .setAppPackage(Config.get("mobile.appPackage"))
                .setNoReset(false)
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));

        String udid = Config.get("mobile.udid");
        if (!udid.isBlank()) {
            options.setUdid(udid);
        }
        String activity = Config.get("mobile.appActivity");
        if (!activity.isBlank()) {
            options.setAppActivity(activity);
        }
        // Allow the launcher and onboarding activities to start.
        options.setCapability("appium:appWaitActivity", "org.wikipedia.*");
        String apk = Config.get("mobile.apkPath");
        if (!apk.isBlank()) {
            Path path = Path.of(apk).toAbsolutePath();
            if (!Files.isRegularFile(path)) {
                throw new IllegalArgumentException("APK not found: " + path);
            }
            options.setApp(path.toString());
        }

        AndroidDriver driver = new AndroidDriver(
                URI.create(Config.get("mobile.serverUrl")).toURL(), options);
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }
}
