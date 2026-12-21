# Todo App – AI-SDLC Capstone (CodeMie)
AI-Assistant Driven SDLC Capstone Project - mm-learning-group-1

Simple Todo app: Spring Boot 3, H2, plain HTML/JS, Selenium + JUnit 5 tests.

## Prerequisites
JDK 17+, Maven 3.9+, Chrome, Git

## Run
mvn spring-boot:run   → http://localhost:8080

## Test
mvn clean test

## Build
mvn clean package → target/todo-app-0.0.1-SNAPSHOT.jar

## Rule: do not rename these UI selectors (Selenium depends on them)
ids: task-input, add-btn, task-list
classes: task-item, title, toggle, delete

## Validation message (EPMCDMETST-80081)
- id: `validation-message` (hidden initially).
- A task title must be non-empty after trimming. Clicking Add with an empty or whitespace-only input does not call the API and shows the message.
- The message is also shown if `POST /api/todos` returns HTTP 400.
- It is hidden as soon as the trimmed input becomes non-empty, and stays hidden after a successful add.

## Clear completed (EPMCDMETST-80080)
- id: `clear-completed-btn`.
- Fetches `GET /api/todos`, selects every todo with `completed=true` from the response (not from the rendered list), sends one `DELETE /api/todos/{id}` per completed todo, waits for all with `Promise.all`, then calls `load()` once.
- It never changes the current filter.

## Filters (EPMCDMETST-80082)
- ids: `filter-all` (every task, default), `filter-active` (not completed), `filter-done` (completed).
- The selected filter is kept in the `currentFilter` variable and applied inside `load()` before items are built, so filtered-out items are not rendered (no CSS hiding).
- Clear completed keeps the current filter.
