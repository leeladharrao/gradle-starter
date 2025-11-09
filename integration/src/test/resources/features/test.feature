Feature: Account to TPP linkage via Kafka event

  # This feature verifies that when a valid Kafka event is published,
  # the application consumes it, processes business logic, and correctly
  # links an account to a TPP ID in DB2.

  Background:
    Given I fetch an active account and segment from Postgres

  Scenario: Publish event and verify DB2 linkage
    When I publish a Kafka Avro event for that account
    Then the application should link the account to a TPP ID in DB2
