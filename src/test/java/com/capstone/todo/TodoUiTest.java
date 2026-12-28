package com.capstone.todo;

import com.capstone.todo.pages.TodoPage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TodoUiTest extends BaseUiTest {

    private TodoPage page;
    private final List<String> createdTitles = new ArrayList<>();

    /** Timestamp-unique title; registered for REST cleanup in @AfterEach. */
    private String uniqueTitle(String prefix) {
        String ts = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
        String title = prefix + " " + ts;
        createdTitles.add(title);
        return title;
    }

    @AfterEach
    void cleanUpCreatedTodos() throws Exception {
        if (createdTitles.isEmpty()) return;
        HttpClient http = HttpClient.newHttpClient();
        HttpResponse<String> res = http.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/api/todos")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        JsonNode todos = new ObjectMapper().readTree(res.body());
        for (JsonNode todo : todos) {
            if (createdTitles.contains(todo.path("title").asText())) {
                try {
                    http.send(HttpRequest.newBuilder(
                                    URI.create(baseUrl() + "/api/todos/" + todo.path("id").asLong()))
                                    .DELETE().build(),
                            HttpResponse.BodyHandlers.discarding());
                } catch (Exception ignored) {
                    // best-effort: task may already be gone
                }
            }
        }
        createdTitles.clear();
    }

    @BeforeEach
    void openApp() {
        page = new TodoPage(driver);
        page.open(baseUrl());
    }

    @Test
    @DisplayName("Scenario: Add a task")
    void addTask() {
        page.addTask("Buy milk");
        assertTrue(page.isTaskVisible("Buy milk"));
    }

    @Test
    @DisplayName("Scenario: Empty task is not added")
    void emptyTaskNotAdded() throws Exception {
        page.waitUntilListLoaded(fetchTodos().size());
        int before = page.taskCount();
        page.addTask("");
        assertEquals(before, page.taskCount());
    }

    @Test
    @DisplayName("Scenario: Complete a task")
    void completeTask() {
        page.addTask("Pay bills");
        assertTrue(page.isTaskVisible("Pay bills"));
        page.completeTask("Pay bills");
        assertTrue(page.isTaskCompleted("Pay bills"));
    }

    @Test
    @DisplayName("Scenario: Delete a task")
    void deleteTask() {
        page.addTask("Old task");
        assertTrue(page.isTaskVisible("Old task"));
        page.deleteTask("Old task");
        assertTrue(page.isTaskGone("Old task"));
    }

    @Test
    @DisplayName("Scenario: Clear completed removes completed tasks")
    void clearCompletedRemovesCompletedTasks() {
        String keep = uniqueTitle("ClearKeep");
        String remove = uniqueTitle("ClearRemove");
        page.addTask(keep);
        assertTrue(page.isTaskVisible(keep));
        page.addTask(remove);
        assertTrue(page.isTaskVisible(remove));
        page.completeTask(remove);
        assertTrue(page.isTaskCompleted(remove));
        page.clickFilterActive();
        assertTrue(page.isTaskGone(remove));
        page.clearCompleted();
        page.clickFilterDone();
        assertTrue(page.isTaskGone(remove));
        page.clickFilterAll();
        assertTrue(page.isTaskVisible(keep));
    }

    @Test
    @DisplayName("Scenario: Active filter hides completed")
    void activeFilterHidesCompleted() {
        String active = uniqueTitle("ActiveOnly");
        String completed = uniqueTitle("CompletedHidden");
        page.addTask(active);
        assertTrue(page.isTaskVisible(active));
        page.addTask(completed);
        assertTrue(page.isTaskVisible(completed));
        page.completeTask(completed);
        assertTrue(page.isTaskCompleted(completed));
        page.clickFilterActive();
        assertTrue(page.isTaskVisible(active));
        assertTrue(page.isTaskGone(completed));
    }

    @Test
    @DisplayName("Scenario: Done filter hides active")
    void doneFilterHidesActive() {
        String active = uniqueTitle("ActiveHidden");
        String done = uniqueTitle("DoneOnly");
        page.addTask(active);
        assertTrue(page.isTaskVisible(active));
        page.addTask(done);
        assertTrue(page.isTaskVisible(done));
        page.completeTask(done);
        assertTrue(page.isTaskCompleted(done));
        page.clickFilterDone();
        assertTrue(page.isTaskVisible(done));
        assertTrue(page.isTaskGone(active));
    }

    @Test
    @DisplayName("Scenario: All filter shows both")
    void allFilterShowsBoth() {
        String active = uniqueTitle("AllActive");
        String done = uniqueTitle("AllDone");
        page.addTask(active);
        assertTrue(page.isTaskVisible(active));
        page.addTask(done);
        assertTrue(page.isTaskVisible(done));
        page.completeTask(done);
        assertTrue(page.isTaskCompleted(done));
        page.clickFilterAll();
        assertTrue(page.isTaskVisible(active));
        assertTrue(page.isTaskVisible(done));
    }

    @Test
    @DisplayName("Scenario: Empty add shows message and does not add")
    void emptyAddShowsValidationMessage() throws Exception {
        page.waitUntilListLoaded(fetchTodos().size());
        int before = page.taskCount();
        page.addTask("");
        assertTrue(page.isValidationMessageVisible());
        assertEquals(before, page.taskCount());
    }

    @Test
    @DisplayName("Scenario: Whitespace-only add shows message and does not add")
    void whitespaceAddShowsValidationMessage() throws Exception {
        page.waitUntilListLoaded(fetchTodos().size());
        int before = page.taskCount();
        page.addTask("   ");
        assertTrue(page.isValidationMessageVisible());
        assertEquals(before, page.taskCount());
    }

    @Test
    @DisplayName("Scenario: Too long title shows message and does not add")
    void longTitleShowsValidationMessage() throws Exception {
        page.waitUntilListLoaded(fetchTodos().size());
        int before = page.taskCount();
        page.addTask("a".repeat(256));
        String message = page.validationMessageText();
        assertTrue(page.isValidationMessageVisible());
        assertEquals(before, page.taskCount());
        assertNotEquals("Task title cannot be blank.", message);
    }

    @Test
    @DisplayName("Scenario: Valid add hides message and adds task")
    void validAddHidesValidationMessage() {
        page.addTask("");
        assertTrue(page.isValidationMessageVisible());
        String title = uniqueTitle("ValidAdd");
        page.addTask(title);
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(
                ExpectedConditions.invisibilityOfElementLocated(By.id("validation-message")));
        assertTrue(page.isTaskVisible(title));
    }
}
