package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckboxPage extends BasePage {
    private static final By HEADING = By.cssSelector("#content h3");

    public CheckboxPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    private By checkbox(int index) {
        return By.cssSelector("#checkboxes input[type='checkbox']:nth-of-type(" + index + ")");
    }

    public boolean isSelected(int index) {
        return visible(checkbox(index)).isSelected();
    }

    public void setSelected(int index, boolean expected) {
        if (isSelected(index) != expected) {
            click(checkbox(index));
        }
        wait.until(ExpectedConditions.elementSelectionStateToBe(checkbox(index), expected));
    }
}
