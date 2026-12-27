package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class SearchPage extends MobilePage {
    private static final By INPUT = id("search_src_text");
    private static final By EDIT_TEXT = AppiumBy.className("android.widget.EditText");
    private static final By RESULT_TITLE = id("page_list_item_title");

    public SearchPage(AndroidDriver driver) {
        super(driver);
    }

    public SearchPage awaitSearch() {
        visible(INPUT, EDIT_TEXT);
        return this;
    }

    public boolean isInputReady() {
        WebElement input = visible(INPUT, EDIT_TEXT);
        return input.isDisplayed() && input.isEnabled();
    }

    public void searchFor(String query) {
        WebElement input = visible(INPUT, EDIT_TEXT);
        input.click();
        input.clear();
        input.sendKeys(query);
    }

    private WebElement result(String expected) {
        return wait.until(d -> driver.findElements(RESULT_TITLE).stream()
                .filter(WebElement::isDisplayed)
                .filter(element -> expected.equals(element.getText()))
                .findFirst().orElse(null));
    }

    public String resultTitle(String expected) {
        return result(expected).getText();
    }

    public ArticlePage openArticle(String expected) {
        result(expected).click();
        return new ArticlePage(driver);
    }

    public void clearSearch() {
        visible(INPUT, EDIT_TEXT).clear();
        wait.until(d -> driver.findElements(RESULT_TITLE).stream().noneMatch(WebElement::isDisplayed));
    }

    public boolean hasVisibleResults() {
        return driver.findElements(RESULT_TITLE).stream().anyMatch(WebElement::isDisplayed);
    }
}
