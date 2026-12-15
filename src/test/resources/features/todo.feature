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