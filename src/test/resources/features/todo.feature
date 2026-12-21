Feature: Manage todo tasks

  Scenario: Add a task
    Given I open the todo app
    When I add a task "Buy milk"
    Then I should see "Buy milk" in the task list

  Scenario: Empty task is not added
    Given I open the todo app
    When I add a task ""
    Then no new task should be added

  Scenario: Complete a task
    Given I open the todo app
    And a task "Pay bills" exists
    When I mark "Pay bills" as done
    Then "Pay bills" should be shown as completed

  Scenario: Delete a task
    Given I open the todo app
    And a task "Old task" exists
    When I delete "Old task"
    Then "Old task" should not be in the list

  # NOTE: no step definitions or Cucumber runner exist in this repo; the scenarios
  # below are documentation only (the Selenium tests in TodoUiTest implement them).

  Scenario: Empty add shows message and does not add
    Given I am on the Todo page
    And I note the task count
    And the "task-input" field is empty
    When I click "add-btn"
    Then the task count is unchanged
    And I see "validation-message"

  Scenario: Whitespace-only add shows message and does not add
    Given I am on the Todo page
    And I note the task count
    And the "task-input" field contains "   "
    When I click "add-btn"
    Then the task count is unchanged
    And I see "validation-message"

  Scenario: Valid add hides message and adds task
    Given I am on the Todo page
    And I have triggered validation by attempting to add a blank task
    When I add a task titled "ValidAdd <YYYYMMDDHHmmss>"
    Then I do not see "validation-message"
    And I see "ValidAdd <YYYYMMDDHHmmss>" in the task list

  Scenario: Clear completed removes completed tasks
    Given I am on the Todo page
    And I have added a task titled "ClearKeep <YYYYMMDDHHmmss>"
    And I have added a task titled "ClearRemove <YYYYMMDDHHmmss>"
    And I have completed the task titled "ClearRemove <YYYYMMDDHHmmss>"
    When I click "clear-completed-btn"
    Then I do not see "ClearRemove <YYYYMMDDHHmmss>" in the task list
    And I see "ClearKeep <YYYYMMDDHHmmss>" in the task list

  Scenario: Active filter hides completed
    Given I am on the Todo page
    And I have added a task titled "ActiveOnly <YYYYMMDDHHmmss>"
    And I have added a task titled "CompletedHidden <YYYYMMDDHHmmss>"
    And I have completed the task titled "CompletedHidden <YYYYMMDDHHmmss>"
    When I click "filter-active"
    Then I see "ActiveOnly <YYYYMMDDHHmmss>" in the task list
    And I do not see "CompletedHidden <YYYYMMDDHHmmss>" in the task list

  Scenario: Done filter hides active
    Given I am on the Todo page
    And I have added a task titled "ActiveHidden <YYYYMMDDHHmmss>"
    And I have added a task titled "DoneOnly <YYYYMMDDHHmmss>"
    And I have completed the task titled "DoneOnly <YYYYMMDDHHmmss>"
    When I click "filter-done"
    Then I see "DoneOnly <YYYYMMDDHHmmss>" in the task list
    And I do not see "ActiveHidden <YYYYMMDDHHmmss>" in the task list

  Scenario: All filter shows both
    Given I am on the Todo page
    And I have added a task titled "AllActive <YYYYMMDDHHmmss>"
    And I have added a task titled "AllDone <YYYYMMDDHHmmss>"
    And I have completed the task titled "AllDone <YYYYMMDDHHmmss>"
    When I click "filter-all"
    Then I see "AllActive <YYYYMMDDHHmmss>" in the task list
    And I see "AllDone <YYYYMMDDHHmmss>" in the task list
