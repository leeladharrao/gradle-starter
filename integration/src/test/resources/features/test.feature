Feature: Testing the feature application

  Scenario: Verify that the application is running
    Given the application is started
    When I check the application status
    Then the application should be running