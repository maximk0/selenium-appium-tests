package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ElementsPage extends BasePage {
    private static final By ADD = By.xpath("//button[normalize-space()='Add Element']");
    private static final By DELETE = By.cssSelector("#elements button.added-manually");

    public ElementsPage(WebDriver driver) {
        super(driver);
    }

    public void add() {
        click(ADD);
    }

    public void removeOne() {
        click(DELETE);
    }

    public void awaitCount(int count) {
        wait.until(ExpectedConditions.numberOfElementsToBe(DELETE, count));
    }

    public int count() {
        return driver.findElements(DELETE).size();
    }
}
