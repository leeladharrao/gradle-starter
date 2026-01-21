Feature: Performance Testing - Event Publishing API
  As a performance tester
  I want to publish multiple events to the API
  So that I can measure the system's performance under load

  Scenario Outline: Publish <event_count> events for account with existing offers
    Given account <account_id> has enrolled offers <existing_offers>
    When I publish <event_count> events to the API with segments <segments>
    Then all events should be successfully published

    Examples:
      | account_id | existing_offers | event_count | segments   |
      | 80000001   | 1001,1002      | 100         | 12,13,14   |
      | 80000002   | 2001           | 250         | 8,9        |
      | 80000003   | 3001,3002,3003 | 500         | 1,2,3      |
