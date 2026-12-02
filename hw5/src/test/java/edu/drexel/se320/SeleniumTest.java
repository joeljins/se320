// Based on the example code at https://www.selenium.dev/documentation/
package edu.drexel.se320;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

public class SeleniumTest {

    // UPDATE THIS PATH
    protected final String uiPath = "file:///C:/Users/joelj/Github/se320/hw5/web/index.html";

    @Test
    public void testOneItem() {
        System.setProperty(
            "webdriver.gecko.driver",
            "C:\\Program Files\\Java\\geckodriver.exe"
        );
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get(uiPath);
            // Find the + to click to display the form to add a todo
            // Looking up by the id, not the name attribute
            WebElement elt = driver.findElement(By.id("controls1plus"));

            // Click on the [+]
            elt.click();

            // Find the form field
            WebElement input = driver.findElement(By.id("itemtoadd"));

            // Make up a todo
            input.sendKeys("Something to do");

            // Find and click the "Add to list" button
            WebElement addButton = driver.findElement(By.id("addbutton"));
            addButton.click();

            /* The first element added to the list will have id "item1"
             * Subsequent list items will have IDs item2, item3, etc.
             * Arguably this is too brittle, but rather than forcing you
             * all to become experts on the DOM, you may assume this is done
             * correctly, and/or you're testing this functionality implicitly. */
            WebElement li = driver.findElement(By.id("item1"));
            // We use startsWith because getText includes the text of the Delete button
            assertTrue(li.getText().startsWith("Something to do"), "Checking correct text for added element");
        } finally {
            driver.quit();
        }
    }

    // Able to reveal the controls
    @Test
    public void testRevealControls() {
        System.setProperty(
            "webdriver.gecko.driver",
            "C:\\Program Files\\Java\\geckodriver.exe"
        );
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get(uiPath);

            WebElement plus = driver.findElement(By.id("controls1plus"));
            WebElement minus = driver.findElement(By.id("controls1minus"));
            WebElement controls = driver.findElement(By.id("controls1"));
            
            assertTrue(plus.isDisplayed());
            assertFalse(minus.isDisplayed());
            assertFalse(controls.isDisplayed());

            plus.click();

            assertFalse(plus.isDisplayed());
            assertTrue(minus.isDisplayed());
            assertTrue(controls.isDisplayed());

        } finally {
            driver.quit();
        }
    }

    @Test
    public void testHideControls() {}

    // Items are added in the correct order
    @Test
    public void testAddItems() {
        System.setProperty(
            "webdriver.gecko.driver",
            "C:\\Program Files\\Java\\geckodriver.exe"
        );
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get(uiPath);

            WebElement plus = driver.findElement(By.id("controls1plus"));
            WebElement controls = driver.findElement(By.id("controls1"));

            plus.click();

            String[] items = {"Item 1", "Item 2", "Item 3"};
            WebElement input = driver.findElement(By.id("itemtoadd"));
            WebElement addButton = driver.findElement(By.id("addbutton"));

            for (String item : items) {
                input.clear();
                input.sendKeys(item);
                addButton.click();
            }

            WebElement list = driver.findElement(By.id("thelist"));
            List<WebElement> listItems = list.findElements(By.tagName("li"));

            for (int i = 0; i < items.length; i++) {
                assertTrue(listItems.get(i).getText().startsWith(items[i]), "Checking correct text for added element");
            }

        } finally {
            driver.quit();
        }
    }

// Items are removed correctly
    @Test
    public void testRemoveItems() {
        System.setProperty(
            "webdriver.gecko.driver",
            "C:\\Program Files\\Java\\geckodriver.exe"
        );
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get(uiPath);

            WebElement plus = driver.findElement(By.id("controls1plus"));

            plus.click();

            String[] items = {"Item 1", "Item 2", "Item 3"};
            WebElement input = driver.findElement(By.id("itemtoadd"));
            WebElement addButton = driver.findElement(By.id("addbutton"));

            for (String item : items) {
                input.clear();
                input.sendKeys(item);
                addButton.click();
            }

            WebElement list = driver.findElement(By.id("thelist"));
            List<WebElement> listItems = list.findElements(By.tagName("li"));

            // Remove second item
            WebElement removeButton = listItems.get(1).findElement(By.tagName("button"));
            removeButton.click();

            listItems = list.findElements(By.tagName("li"));

            // Check only two items
            assertEquals(2, listItems.size(), "Checking correct number of items after removal");

            // Check for correct order of remaining items
            int i = 0;
            for (WebElement item : listItems) {
                if (i==1) continue;
                assertTrue(item.getText().startsWith(items[i]), "Checking correct text for remaining items");
                i++;
            }

            // Check that the second item is no longer present
            assertFalse(listItems.stream().anyMatch(item -> item.getText().startsWith("Item 2")), "Checking that the second item is removed");

        } finally {
            driver.quit();
        }
    }

    @Test
    public void testLimit() {
        System.setProperty(
            "webdriver.gecko.driver",
            "C:\\Program Files\\Java\\geckodriver.exe"
        );
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get(uiPath);

            WebElement plus = driver.findElement(By.id("controls1plus"));

            plus.click();

            String[] items = {"Item 1", "Item 2", "Item 3"};
            WebElement input = driver.findElement(By.id("itemtoadd"));
            WebElement addButton = driver.findElement(By.id("addbutton"));

            // Ensure the add button is initially enabled
            assertTrue(addButton.isDisplayed(), "Checking that the add button is enabled");

            // Add items to the list
            for (String item : items) {
                input.clear();
                input.sendKeys(item);
                addButton.click();
            }

            // Ensure the add button is disabled after adding three items
            assertFalse(addButton.isDisplayed(), "Checking that the add button is disabled");

            WebElement list = driver.findElement(By.id("thelist"));
            List<WebElement> listItems = list.findElements(By.tagName("li"));

            // Remove item
            WebElement removeButton = listItems.get(0).findElement(By.tagName("button"));
            removeButton.click();
            listItems.remove(0);

             // Ensure the add button is enabled again
            assertTrue(addButton.isDisplayed(), "Checking that the add button is enabled");

        } finally {
            driver.quit();
        }
    }

}
