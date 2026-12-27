package portfolio.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class ArticlePage extends MobilePage {
    private static final By WEB_VIEW = AppiumBy.className("android.webkit.WebView");
    private static final By NATIVE_TITLE = id("view_page_title_text");
    private static final By GAMES_PLAY = id("playGameButton");
    private static final By GAMES_CLOSE = id("closeButton");
    private static final By TOOLBAR_GOT_IT = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"Got it\")");

    public ArticlePage(AndroidDriver driver) {
        super(driver);
    }

    public String awaitTitle(String expectedTitle) {
        // First-run overlays may hide the article from the accessibility tree.
        // Handle optional overlays in the same wait as the article title.
        return wait.until(d -> {
            if (findVisible(GAMES_PLAY).isPresent()) {
                findVisible(GAMES_CLOSE)
                        .filter(WebElement::isEnabled)
                        .ifPresent(WebElement::click);
                return null;
            }

            var toolbarTip = findVisible(TOOLBAR_GOT_IT)
                    .filter(WebElement::isEnabled);
            if (toolbarTip.isPresent()) {
                toolbarTip.get().click();
                return null;
            }

            // Only article-specific elements can satisfy the title check.
            for (WebElement webView : driver.findElements(WEB_VIEW)) {
                if (!webView.isDisplayed()) {
                    continue;
                }
                for (WebElement heading : webView.findElements(By.xpath(
                        ".//*[@text=" + xpathLiteral(expectedTitle)
                                + " or @content-desc=" + xpathLiteral(expectedTitle) + "]"))) {
                    if (heading.isDisplayed()) {
                        String text = heading.getText();
                        return text.isBlank() ? heading.getAttribute("content-desc") : text;
                    }
                }
            }
            return findVisible(NATIVE_TITLE)
                    .map(WebElement::getText)
                    .filter(expectedTitle::equals)
                    .orElse(null);
        });
    }

    private static String xpathLiteral(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }
        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }
        throw new IllegalArgumentException("Unsupported title with both quote types");
    }
}
