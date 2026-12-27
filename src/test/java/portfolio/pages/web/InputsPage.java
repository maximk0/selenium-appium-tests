package portfolio.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class InputsPage extends BasePage {
    private static final By INPUT = By.cssSelector("input[type='number']");

    public InputsPage(WebDriver driver) {
        super(driver);
    }

    public void enterNumber(String number) {
        WebElement input = visible(INPUT);
        input.clear();
        input.sendKeys(number);
    }

    public String value() {
        return visible(INPUT).getDomProperty("value");
    }
}
