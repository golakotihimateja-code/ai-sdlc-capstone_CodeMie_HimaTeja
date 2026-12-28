package com.capstone.todo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TodoPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public TodoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    private String itemXpath(String title) {
        return "//li[contains(@class,'task-item')][.//span[contains(@class,'title') "
                + "and normalize-space(text())='" + title + "']]";
    }

    public void open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("task-input")));
    }

    public void addTask(String title) {
        driver.findElement(By.id("task-input")).sendKeys(title);
        driver.findElement(By.id("add-btn")).click();
    }

    /** Waits for the page's GET /api/todos to finish and the list to show that many items. */
    public void waitUntilListLoaded(int expectedCount) {
        wait.until(d -> (Boolean) ((JavascriptExecutor) d).executeScript(
                "return performance.getEntriesByType('resource')"
                        + ".some(e => e.name.endsWith('/api/todos'));")
                && taskCount() == expectedCount);
    }

    public int taskCount() {
        return driver.findElements(By.cssSelector("li.task-item")).size();
    }

    public boolean isTaskVisible(String title) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(itemXpath(title))));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void completeTask(String title) {
        driver.findElement(By.xpath(itemXpath(title) + "//input[@type='checkbox']")).click();
    }

    public boolean isTaskCompleted(String title) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath(itemXpath(title) + "//span[contains(@class,'done')]")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void deleteTask(String title) {
        driver.findElement(By.xpath(itemXpath(title) + "//button[contains(@class,'delete')]")).click();
    }

    public boolean isTaskGone(String title) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(itemXpath(title))));
    }

    public void clickFilterAll() {
        driver.findElement(By.id("filter-all")).click();
    }

    public void clickFilterActive() {
        driver.findElement(By.id("filter-active")).click();
    }

    public void clickFilterDone() {
        driver.findElement(By.id("filter-done")).click();
    }

    public void clearCompleted() {
        driver.findElement(By.id("clear-completed-btn")).click();
    }

    /** Waits for the message to be shown (a server 400 arrives asynchronously) and returns its text. */
    public String validationMessageText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("validation-message"))).getText();
    }

    public boolean isValidationMessageVisible() {
        var found = driver.findElements(By.id("validation-message"));
        return !found.isEmpty() && found.get(0).isDisplayed();
    }
}
