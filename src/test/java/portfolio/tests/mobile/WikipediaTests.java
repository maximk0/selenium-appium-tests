package portfolio.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import portfolio.driver.DriverFactory;
import portfolio.pages.mobile.ExplorePage;
import portfolio.pages.mobile.SearchPage;
import portfolio.utils.FailureArtifacts;

import static org.testng.Assert.*;

public class WikipediaTests {
    private AndroidDriver driver;
    private ExplorePage explore;

    @BeforeMethod
    public void setUp() throws Exception {
        driver = DriverFactory.android();
        explore = new ExplorePage(driver).awaitHome();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            try {
                FailureArtifacts.capture(driver, result);
            } finally {
                driver.quit();
                driver = null;
            }
        }
    }

    @Test(description = "MOB-01: Explore screen opens an editable search field")
    public void homeScreenOpensSearch() {
        assertTrue(explore.hasSearchControl(), "Search control must be visible");
        assertTrue(explore.openSearch().isInputReady(), "Search field must be enabled");
    }

    @DataProvider(name = "articles")
    public Object[][] articles() {
        return new Object[][] {
                {"Albert Einstein", "Albert Einstein"},
                {"Eiffel Tower", "Eiffel Tower"}
        };
    }

    @Test(dataProvider = "articles", description = "MOB-02: Search returns the expected article")
    public void searchReturnsExpectedArticle(String query, String title) {
        SearchPage search = explore.openSearch();
        search.searchFor(query);
        assertEquals(search.resultTitle(title), title, "Expected article missing from results");
    }

    @Test(description = "MOB-03: The selected article opens with the correct title")
    public void articleOpensWithCorrectTitle() {
        String title = "Albert Einstein";
        SearchPage search = explore.openSearch();
        search.searchFor(title);
        assertEquals(search.openArticle(title).awaitTitle(title), title, "Unexpected article title");
    }

    @Test(description = "MOB-04: Clearing query removes search results")
    public void clearingQueryRemovesResults() {
        SearchPage search = explore.openSearch();
        search.searchFor("Eiffel Tower");
        assertEquals(search.resultTitle("Eiffel Tower"), "Eiffel Tower");
        search.clearSearch();
        assertTrue(search.isInputReady());
        assertFalse(search.hasVisibleResults(), "Old search results should disappear");
    }
}
