package portfolio.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FailureArtifacts {
    private FailureArtifacts() {}

    public static void capture(WebDriver driver, ITestResult result) {
        if (driver == null || result.isSuccess()) {
            return;
        }
        String name = result.getMethod().getMethodName() + "-" + System.nanoTime();
        Path directory = Path.of("target", "failure-artifacts");
        try {
            Files.createDirectories(directory);
            if (driver instanceof TakesScreenshot screen) {
                Files.write(directory.resolve(name + ".png"), screen.getScreenshotAs(OutputType.BYTES));
            }
        } catch (Exception e) {
            Reporter.log("Screenshot unavailable: " + e.getMessage(), true);
        }
        try {
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(name + ".xml"), driver.getPageSource(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Reporter.log("Page source unavailable: " + e.getMessage(), true);
        }
    }
}
