package com.capstone.todo;

import com.capstone.todo.pages.TodoPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TodoUiTest extends BaseUiTest {

    private TodoPage page;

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
    void emptyTaskNotAdded() {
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
}