# PLAN.md — Epic EPMCDMETST-80079 (Todo usability enhancements)

Scope: Implement three small usability enhancements in the Todo UI (plain HTML/JS) and add/adjust Selenium + Gherkin coverage.

Constraints (must obey):
- Never rename existing UI selectors:
  - ids: `task-input`, `add-btn`, `task-list`
  - classes: `task-item`, `title`, `toggle`, `delete`, `done`
- Do not add any class containing `"done"` except the existing one on `span.title` (`span.title.done`).
- Do not change the `li.task-item` structure or the title text content (tests locate by `normalize-space(text())`).
- Clear completed must:
  - fetch via `GET /api/todos`
  - select `completed=true` from the response (not from the rendered list)
  - send one `DELETE /api/todos/{id}` per completed todo
  - wait with `Promise.all`
  - call `load()` once after all deletes
  - keep the current filter unchanged
- Filters must:
  - maintain `currentFilter` variable
  - apply filter inside `load()`
  - filtered-out items are never rendered
- Validation:
  - `#validation-message` hidden initially
  - shown on blank/whitespace add attempt and on HTTP 400 from POST
  - hidden after a valid add succeeds
  - additionally: hide `#validation-message` as soon as trimmed input is non-empty (before POST); re-show only on a 400
- DB persists (H2 file): tests must use timestamp-unique titles and delete their own tasks in `@AfterEach`.

---

## Acceptance Criteria (quoted from `customfield_12700`)

### Story EPMCDMETST-80080 — Clear completed tasks
1. **Scenario: Clear completed removes completed tasks**
   - Given I am on the Todo page
   - And I have added a task titled "ClearKeep <YYYYMMDDHHmmss>"
   - And I have added a task titled "ClearRemove <YYYYMMDDHHmmss>"
   - And I have completed the task titled "ClearRemove <YYYYMMDDHHmmss>"
   - When I click "clear-completed-btn"
   - Then I do not see "ClearRemove <YYYYMMDDHHmmss>" in the task list
   - And I see "ClearKeep <YYYYMMDDHHmmss>" in the task list

### Story EPMCDMETST-80081 — Block empty/blank task adds with inline feedback
1. **Scenario: Empty add shows message and does not add**
   - Given I am on the Todo page
   - And I note the task count
   - And the "task-input" field is empty
   - When I click "add-btn"
   - Then the task count is unchanged
   - And I see "validation-message"

2. **Scenario: Whitespace-only add shows message and does not add**
   - Given I am on the Todo page
   - And I note the task count
   - And the "task-input" field contains "   "
   - When I click "add-btn"
   - Then the task count is unchanged
   - And I see "validation-message"

3. **Scenario: Valid add hides message and adds task**
   - Given I am on the Todo page
   - And I have triggered validation by attempting to add a blank task
   - When I add a task titled "ValidAdd <YYYYMMDDHHmmss>"
   - Then I do not see "validation-message"
   - And I see "ValidAdd <YYYYMMDDHHmmss>" in the task list

### Story EPMCDMETST-80082 — Filter tasks (All / Active / Done)
1. **Scenario: Active filter hides completed**
   - Given I am on the Todo page
   - And I have added a task titled "ActiveOnly <YYYYMMDDHHmmss>"
   - And I have added a task titled "CompletedHidden <YYYYMMDDHHmmss>"
   - And I have completed the task titled "CompletedHidden <YYYYMMDDHHmmss>"
   - When I click "filter-active"
   - Then I see "ActiveOnly <YYYYMMDDHHmmss>" in the task list
   - And I do not see "CompletedHidden <YYYYMMDDHHmmss>" in the task list

2. **Scenario: Done filter hides active**
   - Given I am on the Todo page
   - And I have added a task titled "ActiveHidden <YYYYMMDDHHmmss>"
   - And I have added a task titled "DoneOnly <YYYYMMDDHHmmss>"
   - And I have completed the task titled "DoneOnly <YYYYMMDDHHmmss>"
   - When I click "filter-done"
   - Then I see "DoneOnly <YYYYMMDDHHmmss>" in the task list
   - And I do not see "ActiveHidden <YYYYMMDDHHmmss>" in the task list

3. **Scenario: All filter shows both**
   - Given I am on the Todo page
   - And I have added a task titled "AllActive <YYYYMMDDHHmmss>"
   - And I have added a task titled "AllDone <YYYYMMDDHHmmss>"
   - And I have completed the task titled "AllDone <YYYYMMDDHHmmss>"
   - When I click "filter-all"
   - Then I see "AllActive <YYYYMMDDHHmmss>" in the task list
   - And I see "AllDone <YYYYMMDDHHmmss>" in the task list

---

## Current-state table (story | acceptance criterion | already in code?)

Notes about current code:
- Backend endpoints exist: `GET /api/todos`, `POST /api/todos` (with `@Valid`), `PUT /api/todos/{id}/toggle`, `DELETE /api/todos/{id}`.
- UI already supports load/add/toggle/delete, trims blank input, and applies completed styling via `span.title.done`.
- No filter controls, no clear-completed button, no validation message element in the repo currently visible via search.

| Story | Acceptance criterion (scenario) | Already in code? |
|---|---|---|
| 80081 | Empty add shows message and does not add | **Partial** (blank/trim handling exists; message does not) |
| 80081 | Whitespace-only add shows message and does not add | **Partial** (trim handling exists; message does not) |
| 80081 | Valid add hides message and adds task | **Partial** (add exists; hide/show message does not) |
| 80080 | Clear completed removes completed tasks | **No** (no button/flow) |
| 80082 | Active filter hides completed | **No** |
| 80082 | Done filter hides active | **No** |
| 80082 | All filter shows both | **No** |

---

## Files to change (file | change | story)

| File | Change | Story |
|---|---|---|
| `src/main/resources/static/index.html` | Add `#validation-message` (hidden by default); show/hide logic on blank input and on 400 from POST; hide immediately when trimmed input becomes non-empty (before POST); hide after successful add | 80081 |
| `src/main/resources/static/index.html` | Add `#clear-completed-btn` and implement clear completed flow: `GET /api/todos` → filter completed=true → `DELETE` per id → `Promise.all` → `load()` once; do not change current filter | 80080 |
| `src/main/resources/static/index.html` | Add filter controls `#filter-all/#filter-active/#filter-done`; maintain `currentFilter`; apply filter inside `load()` such that filtered-out items are not rendered | 80082 |
| `src/test/java/com/capstone/todo/pages/TodoPage.java` | Add helpers: `clearCompleted()`, `isValidationMessageVisible()`, `isTaskGone(title)`, `clickFilterAll()`, `clickFilterActive()`, `clickFilterDone()` | 80080/80081/80082 |
| `src/test/java/com/capstone/todo/TodoUiTest.java` | Add new Selenium tests for validation (3), clear-completed (1), filters (3); implement timestamp-unique titles; implement `@AfterEach` cleanup using REST API (HttpClient) to delete tasks created by the test by title | 80080/80081/80082 |
| `src/test/resources/features/todo.feature` | Add scenarios matching `customfield_12700` under the existing `Feature` block (do not add multiple `Feature:` blocks) | 80080/80081/80082 |
| `README.md` | Document new controls/ids and behavior for validation, clear completed, filters | 80080/80081/80082 |

(Backend files `TodoController.java`, `Todo.java` are expected to remain unchanged; validation 400 behavior already exists via `@NotBlank` + `@Valid`.)

---

## New HTML ids

Do not rename existing ids/classes; add only:

- `validation-message` (inline feedback element; hidden initially)
- `clear-completed-btn`
- `filter-all`
- `filter-active`
- `filter-done`

---

## Tests to add

### Selenium (JUnit) scenarios to implement (in `TodoUiTest.java`)
All new tests must:
- Use unique titles by appending a timestamp token in place of `<YYYYMMDDHHmmss>` (e.g., `String ts = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());`)
- Track created titles in a list per test instance
- Cleanup in `@AfterEach` using REST API calls via `java.net.http.HttpClient`:
  - `GET http://localhost:<port>/api/todos`
  - find todo ids whose `title` matches created titles
  - `DELETE /api/todos/{id}` for each match
  - best-effort; tolerate already-gone tasks

#### Assertions for removed/not-visible
- Use `TodoPage.isTaskGone(title)` for all “not visible / removed” assertions.

1) **Validation — Empty add shows message and does not add**
- Arrange: open page, record `taskCount()`, ensure input is empty
- Act: click Add
- Assert: count unchanged; `isValidationMessageVisible()` true

2) **Validation — Whitespace-only add shows message and does not add**
- Arrange: open page, record count; type `"   "` into input
- Act: click Add
- Assert: count unchanged; validation visible

3) **Validation — Valid add hides message and adds task**
- Arrange: trigger validation first (click Add with empty input)
- Act: add unique `"ValidAdd <ts>"`
- Assert:
  - wait with `ExpectedConditions.invisibilityOfElementLocated(By.id("validation-message"))`
  - task is visible
- Cleanup: REST API delete by title

4) **Clear completed — keep filter and delete completed**
- Arrange:
  - Create `"ClearKeep <ts>"` and `"ClearRemove <ts>"`
  - Complete `"ClearRemove <ts>"`
  - Select **Active** filter (so completed item is filtered-out)
- Act: click `clear-completed-btn`
- Assert:
  - Switch to **Done** filter
  - Confirm `isTaskGone("ClearRemove <ts>")`
  - (Optionally) switch to All and confirm `ClearKeep` exists
- Cleanup: REST API delete by title (defensive for both titles)

5) **Filters — Active filter hides completed**
- Arrange: add `"ActiveOnly <ts>"` and `"CompletedHidden <ts>"`, complete `"CompletedHidden <ts>"`
- Act: click Active filter
- Assert: ActiveOnly visible; `isTaskGone(CompletedHidden)`
- Cleanup: REST API delete by title (defensive)

6) **Filters — Done filter hides active**
- Arrange: add `"ActiveHidden <ts>"` and `"DoneOnly <ts>"`, complete `"DoneOnly <ts>"`
- Act: click Done filter
- Assert: DoneOnly visible; `isTaskGone(ActiveHidden)`
- Cleanup: REST API delete by title (defensive)

7) **Filters — All filter shows both**
- Arrange: add `"AllActive <ts>"` and `"AllDone <ts>"`, complete `"AllDone <ts>"`
- Act: click All filter
- Assert: both visible
- Cleanup: REST API delete by title (defensive)

### Gherkin scenarios (in `src/test/resources/features/todo.feature`)
- Do not add multiple `Feature:` blocks.
- Add new scenarios under the existing `Feature` in `todo.feature`, keeping scenario texts aligned to `customfield_12700`.

### New TodoPage helpers (in `TodoPage.java`)
Add methods (using the required ids):
- `public void clearCompleted()` → click `By.id("clear-completed-btn")`
- `public boolean isValidationMessageVisible()` → locate `By.id("validation-message")` and return displayed state; if not present, return false (but in target UI it should exist).
- `public boolean isTaskGone(String title)` → wait for absence (or invisibility) of the item XPath; return true if not present within timeout.
- `public void clickFilterAll()` → click `By.id("filter-all")`
- `public void clickFilterActive()` → click `By.id("filter-active")`
- `public void clickFilterDone()` → click `By.id("filter-done")`

Implementation notes:
- Because filtered-out items are not rendered, existing `taskCount()` and `isTaskVisible(title)` continue to be valid for positive assertions.
- For validation hide assertions, prefer `ExpectedConditions.invisibilityOfElementLocated(By.id("validation-message"))`.

---

## Dev / Test / Docs tasks per story (mapped to sub-tasks 80083–80091)

### Story 80081 — Validation message
- **EPMCDMETST-80086 (Dev):** Trim input, block blank adds, show/hide `#validation-message`
  - Add `#validation-message` element to `index.html` (hidden initially via inline style or CSS)
  - On Add click:
    - read and trim `#task-input` value
    - if empty: do not POST; show message; return
    - if non-empty: hide the message immediately (before POST)
    - attempt POST; if response is 400: show message; do not add to list
  - On successful add: keep message hidden
- **EPMCDMETST-80087 (Test):** Add `isValidationMessageVisible()` + 3 UI scenarios
  - Add TodoPage helper
  - Add JUnit tests for empty, whitespace-only, valid add hides message (wait with invisibility)
  - Ensure unique titles and REST-API cleanup in `@AfterEach`
- **EPMCDMETST-80088 (Docs):** Document validation and `validation-message` id
  - Update README: rule “non-empty after trimming”, when it shows, and it hides after success / when user enters non-blank input

### Story 80080 — Clear completed
- **EPMCDMETST-80083 (Dev):** Add Clear completed button and delete all completed todos
  - Add button `#clear-completed-btn`
  - Implement clear function:
    - `fetch('/api/todos')`
    - filter `completed === true`
    - map to `fetch('/api/todos/{id}', {method:'DELETE'})`
    - `await Promise.all(deletes)`
    - `await load()` once
    - must NOT reset/override `currentFilter`
- **EPMCDMETST-80084 (Test):** Add Clear completed UI coverage (TodoPage + todo.feature)
  - Add TodoPage `clearCompleted()`
  - Implement JUnit test: select Active → clear → switch Done → confirm removed is gone (use `isTaskGone`)
  - Add matching Gherkin scenario in `todo.feature`
  - Ensure unique titles and REST-API cleanup in `@AfterEach`
- **EPMCDMETST-80085 (Docs):** Document Clear completed behavior and `clear-completed-btn`
  - Update README with behavior and selector

### Story 80082 — Filters
- **EPMCDMETST-80089 (Dev):** Add filters and filter in `load()`
  - Add filter controls: `#filter-all`, `#filter-active`, `#filter-done`
  - Introduce `let currentFilter = 'all'` (or similar) at script scope
  - On filter click: update `currentFilter` and call `load()`
  - Inside `load()`:
    - fetch todos
    - filter the array according to `currentFilter`
    - render only the filtered list items (do not render filtered-out items)
- **EPMCDMETST-80090 (Test):** Filters UI tests + TodoPage helpers
  - Add click helpers in TodoPage
  - Add 3 JUnit tests for Active/Done/All behaviors (use `isTaskGone` for negative assertions)
  - Add matching Gherkin scenarios in `todo.feature`
  - Ensure unique titles and REST-API cleanup in `@AfterEach`
- **EPMCDMETST-80091 (Docs):** Document filters and ids
  - Update README with meaning of each filter and ids; explicitly note “filtered-out items are not rendered”

---

## Order of work

1) **Validation (80081 / sub-tasks 80086–80088)**
   - Implement `#validation-message` and logic
   - Add TodoPage `isValidationMessageVisible()` and `isTaskGone()`
   - Add JUnit tests (3) + REST-API cleanup
   - Update README
   - Add scenarios to existing `todo.feature` feature block

2) **Clear completed (80080 / sub-tasks 80083–80085)**
   - Add `#clear-completed-btn` and clear flow using GET + per-id DELETE + `Promise.all` + `load()` once
   - Add TodoPage `clearCompleted()`
   - Add JUnit test with required filter-switch steps (negative assertions via `isTaskGone`)
   - Update README
   - Add scenario to `todo.feature`

3) **Filters (80082 / sub-tasks 80089–80091)**
   - Add filter controls + `currentFilter` + apply filter in `load()`
   - Add TodoPage filter click helpers
   - Add JUnit tests (3) + REST-API cleanup
   - Update README
   - Add scenarios to `todo.feature`

---

## Risks

1) **Mismatch risk: story Description vs `customfield_12700`**
- The stories’ Descriptions may include older “Acceptance Criteria (Gherkin)” text; the source of truth is `customfield_12700`.
- Risk: reviewers follow Description instead of `customfield_12700`.

2) **Flaky UI tests due to async rendering**
- `load()` is async; after clicking filter/clear, the DOM updates after fetches.
- Mitigation: explicit waits in `TodoPage`.

3) **Persistent H2 DB causing test collisions**
- Accumulated data can affect assertions.
- Mitigation: unique titles + REST-API cleanup in `@AfterEach`.

4) **Clear completed deletes ALL completed todos (including leftovers)**
- If earlier runs left completed tasks, clicking Clear completed can remove them.
- Mitigation: UI tests must not run in parallel; keep test data isolated and avoid relying on global completed state.

5) **Clear completed must not depend on rendered list**
- If implemented by scanning DOM under current filter, it will miss items.
- Mitigation: implement strictly via GET `/api/todos`.

6) **Filtered-out items “not rendered” requirement**
- If implemented with CSS hide/show, `taskCount()` and element-based assertions won’t reflect the filter.
- Mitigation: filter before rendering in `load()`.

7) **Tooling mismatch risk (Playwright vs Selenium)**
- Capstone brief references Playwright, but this repo uses Selenium + JUnit.
- Mitigation: proceed with Selenium unless/until mentor confirms a tooling migration.
