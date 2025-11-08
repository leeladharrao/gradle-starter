#Feature: Testing the feature application
#
#  Scenario: Verify that the application is running
#    Given the application is started
#    When I check the application status
#    Then the application should be running
#
#
#Feature: Produce dynamic  Kafka message
#
#  Scenario Outline: Send Kafka message with dynamic Avro payload
#    Given I have a valid Avro schema for the event
#    When I create an event message with:
#      | name    | <eventName> |
#      | addinfo | <addinffo>  |
#    And I send the message to topic "<topic>"
#    Then the Kafka message should be produced successfully
#
#    Examples:
#      | eventName    | addinffo |
#      | UserCreated  | eventtrigger    |
#      | CourseUpdate | API      |
#
#
#  @integration @kafka @db2 @avro
#  Feature: Produce Kafka messages and validate
#
#  Background:
#    Given a running Spring Test context with Kafka
#    And a id Kafka topic "<topic>"
#
#  Scenario Outline: Send message (built via RecordBuilder) and validate
#    Given I build an Avro message with:
#      """
#      {
#        "header": {
#          "name": "<name>",
#        },
#        "payload": {
#          "addinfo": <addinfo>
#        }
#      }
#      """
#    And I set Kafka headers:
#      | key          | value           |
#      | message-type | "<messageType>" |
#    When I send the message to topic "<topic>" using AvroRecordBuilder with schema "avro/schema/message.avsc"
#    Then the DB2 table "<dbTable>" should contain a row where:
#      | column | value    |
#      | name   | "<name>" |
#    And the number of present data stored for addinfo <addinfo> should be <presentCount>
#
#    Examples: Avro and Raw JSON dynamic cases
#      | topic        | name |
#      | test-topic-1 |    name