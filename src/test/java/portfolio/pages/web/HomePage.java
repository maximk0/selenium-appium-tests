package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import portfolio.config.Config;

public class HomePage extends BasePage {
    private static final By HEADING = By.cssSelector("#content h1");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(Config.get("web.baseUrl"));
        visible(HEADING);
        return this;
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public CheckboxPage openCheckboxes() {
        click(By.linkText("Checkboxes"));
        return new CheckboxPage(driver);
    }

    public DropdownPage openDropdown() {
        click(By.linkText("Dropdown"));
        return new DropdownPage(driver);
    }

    public ElementsPage openElements() {
        click(By.linkText("Add/Remove Elements"));
        return new ElementsPage(driver);
    }

    public DynamicLoadingPage openDynamicLoading() {
        click(By.linkText("Dynamic Loading"));
        return new DynamicLoadingPage(driver);
    }

    public InputsPage openInputs() {
        click(By.linkText("Inputs"));
        return new InputsPage(driver);
    }
}
