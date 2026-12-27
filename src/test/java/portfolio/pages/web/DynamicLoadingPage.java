package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DynamicLoadingPage extends BasePage {
    private static final By EXAMPLE_ONE = By.partialLinkText("Example 1:");
    private static final By START = By.cssSelector("#start button");
    private static final By RESULT = By.cssSelector("#finish h4");

    public DynamicLoadingPage(WebDriver driver) {
        super(driver);
    }

    public void openExample() {
        click(EXAMPLE_ONE);
        visible(START);
    }

    public boolean isResultVisible() {
        return driver.findElements(RESULT).stream().anyMatch(element -> element.isDisplayed());
    }

    public void start() {
        click(START);
    }

    public String awaitResult() {
        return visible(RESULT).getText();
    }
}
