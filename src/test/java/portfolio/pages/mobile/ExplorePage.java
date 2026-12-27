package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class ExplorePage extends MobilePage {
    private static final By SKIP = id("fragment_onboarding_skip_button");
    private static final By SEARCH_CONTAINER = id("search_container");
    private static final By SEARCH_HINT = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"Search Wikipedia\")");
    private static final By SEARCH_TAB = AppiumBy.accessibilityId("Search");

    public ExplorePage(AndroidDriver driver) {
        super(driver);
    }

    public ExplorePage awaitHome() {
        // Fresh installations display onboarding; other launches may show Explore directly.
        wait.until(d -> {
            var skip = findVisible(SKIP);
            if (skip.isPresent()) {
                skip.get().click();
                return false;
            }
            return findVisible(SEARCH_CONTAINER, SEARCH_HINT, SEARCH_TAB).isPresent();
        });
        return this;
    }

    public boolean hasSearchControl() {
        return visible(SEARCH_CONTAINER, SEARCH_HINT, SEARCH_TAB).isDisplayed();
    }

    public SearchPage openSearch() {
        click(SEARCH_CONTAINER, SEARCH_HINT, SEARCH_TAB);
        return new SearchPage(driver).awaitSearch();
    }
}
