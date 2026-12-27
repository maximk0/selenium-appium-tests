package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import portfolio.config.Config;

import java.util.Optional;

abstract class MobilePage {
    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    protected MobilePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout("mobile.timeoutSeconds"));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected static By id(String name) {
        return AppiumBy.id("org.wikipedia:id/" + name);
    }

    protected Optional<WebElement> findVisible(By... locators) {
        for (By locator : locators) {
            for (WebElement element : driver.findElements(locator)) {
                if (element.isDisplayed()) {
                    return Optional.of(element);
                }
            }
        }
        return Optional.empty();
    }

    protected WebElement visible(By... locators) {
        return wait.until(d -> findVisible(locators).orElse(null));
    }

    protected void click(By... locators) {
        wait.until(d -> findVisible(locators).filter(WebElement::isEnabled).orElse(null)).click();
    }
}
