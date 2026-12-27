package portfolio.tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import portfolio.driver.DriverFactory;
import portfolio.pages.web.*;
import portfolio.utils.FailureArtifacts;

import static org.testng.Assert.*;

public class InternetTests {
    private WebDriver driver;
    private HomePage home;

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.web();
        home = new HomePage(driver).open();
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

    @Test(description = "WEB-01: The home page displays its heading")
    public void homePageDisplaysHeading() {
        assertEquals(home.heading(), "Welcome to the-internet", "Unexpected home page heading");
    }

    @Test(description = "WEB-02: Navigation opens the checkbox page")
    public void checkboxNavigationOpensCorrectPage() {
        CheckboxPage page = home.openCheckboxes();
        assertEquals(page.heading(), "Checkboxes");
        assertEquals(java.net.URI.create(driver.getCurrentUrl()).getPath(), "/checkboxes");
    }

    @Test(description = "WEB-03: Both checkboxes change state independently")
    public void checkboxesChangeState() {
        CheckboxPage page = home.openCheckboxes();
        assertFalse(page.isSelected(1), "First checkbox should initially be unchecked");
        assertTrue(page.isSelected(2), "Second checkbox should initially be checked");

        page.setSelected(1, true);
        assertTrue(page.isSelected(1));
        assertTrue(page.isSelected(2), "Other checkbox state must not change");

        page.setSelected(2, false);
        assertTrue(page.isSelected(1));
        assertFalse(page.isSelected(2));
    }

    @DataProvider(name = "options")
    public Object[][] options() {
        return new Object[][] { {"Option 1"}, {"Option 2"} };
    }

    @Test(dataProvider = "options", description = "WEB-04: Dropdown selects the requested option")
    public void dropdownSelectsRequestedOption(String option) {
        DropdownPage page = home.openDropdown();
        page.select(option);
        assertEquals(page.selectedOption(), option);
    }

    @Test(description = "WEB-05: Elements can be added and removed")
    public void elementsCanBeAddedAndRemoved() {
        ElementsPage page = home.openElements();
        assertEquals(page.count(), 0, "No delete buttons should be present initially");

        page.add();
        page.add();
        page.awaitCount(2);
        assertEquals(page.count(), 2);

        page.removeOne();
        page.awaitCount(1);
        assertEquals(page.count(), 1);

        page.removeOne();
        page.awaitCount(0);
        assertEquals(page.count(), 0);
    }

    @Test(description = "WEB-06: Dynamic content becomes visible after Start")
    public void dynamicContentLoads() {
        DynamicLoadingPage page = home.openDynamicLoading();
        page.openExample();
        assertFalse(page.isResultVisible(), "Result should be hidden before Start");
        page.start();
        assertEquals(page.awaitResult(), "Hello World!", "Dynamic content should load");
    }

    @Test(description = "WEB-07: Numeric input accepts and replaces numbers")
    public void numericInputAcceptsAndReplacesValue() {
        InputsPage page = home.openInputs();
        page.enterNumber("42");
        assertEquals(page.value(), "42");

        page.enterNumber("125");
        assertEquals(page.value(), "125");
    }
}
