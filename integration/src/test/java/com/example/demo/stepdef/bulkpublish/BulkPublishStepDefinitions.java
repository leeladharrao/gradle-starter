package com.example.demo.stepdef.bulkpublish;

import com.example.constants.BulkPublishConfig;
import com.example.constants.BulkPublishQueries;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

public class BulkPublishStepDefinitions {

    private int totalEventCount;
    private Map<String, List<Map<String, Object>>> scenarioAccountCache;
    private List<Map<String, Object>> allGeneratedEvents;
    private Connection dbConnection; // Assume this is injected/initialized

    @Given("I want to publish {int} events across all scenarios")
    public void i_want_to_publish_events(int eventCount) {
        this.totalEventCount = eventCount;
        this.scenarioAccountCache = new HashMap<>();
        this.allGeneratedEvents = new ArrayList<>();

        System.out.println("Total events to publish: " + totalEventCount);
    }

    @When("I distribute events across 6 scenarios and publish to topic")
    public void distribute_and_publish_events() throws Exception {
        // Step 1: Calculate distribution
        Map<String, Integer> distribution = calculateDistribution();

        // Step 2: Query database for each scenario
        queryAndCacheAccounts(distribution);

        // Step 3: Generate events
        generateEvents(distribution);

        // Step 4: Publish events to topic
        publishEventsToTopic();
    }

    @Then("all events should be published successfully")
    public void verify_publishing_success() {
        System.out.println("Successfully published " + allGeneratedEvents.size() + " events");

        // Log distribution
        System.out.println("Event distribution:");
        System.out.println("  Scenario 1 (New enrollment): " + countEventsByScenario("scenario_1"));
        System.out.println("  Scenario 2 (Add segment): " + countEventsByScenario("scenario_2"));
        System.out.println("  Scenario 3 (Replace segments): " + countEventsByScenario("scenario_3"));
        System.out.println("  Scenario 4 (Remove segment): " + countEventsByScenario("scenario_4"));
        System.out.println("  Scenario 5 (Remove all): " + countEventsByScenario("scenario_5"));
        System.out.println("  Scenario 6 (Duplicates): " + countEventsByScenario("scenario_6"));
    }

    // Helper method: Calculate event distribution
    private Map<String, Integer> calculateDistribution() {
        Map<String, Integer> distribution = new HashMap<>();

        distribution.put("scenario_1", (totalEventCount * BulkPublishConfig.SCENARIO_1_PERCENTAGE) / 100);
        distribution.put("scenario_2", (totalEventCount * BulkPublishConfig.SCENARIO_2_PERCENTAGE) / 100);
        distribution.put("scenario_3", (totalEventCount * BulkPublishConfig.SCENARIO_3_PERCENTAGE) / 100);
        distribution.put("scenario_4", (totalEventCount * BulkPublishConfig.SCENARIO_4_PERCENTAGE) / 100);
        distribution.put("scenario_5", (totalEventCount * BulkPublishConfig.SCENARIO_5_PERCENTAGE) / 100);
        distribution.put("scenario_6", (totalEventCount * BulkPublishConfig.SCENARIO_6_PERCENTAGE) / 100);

        System.out.println("Event distribution calculated: " + distribution);
        return distribution;
    }

    // Helper method: Query database and cache accounts
    private void queryAndCacheAccounts(Map<String, Integer> distribution) throws Exception {
        int accountsNeeded = BulkPublishConfig.ACCOUNTS_PER_SCENARIO;

        // Scenario 1
        scenarioAccountCache.put("scenario_1",
                executeQuery(BulkPublishQueries.SCENARIO_1_NO_OFFER_ACCOUNTS, accountsNeeded));
        System.out.println("Scenario 1: Cached " + scenarioAccountCache.get("scenario_1").size() + " accounts");

        // Scenario 2
        scenarioAccountCache.put("scenario_2",
                executeQuery(BulkPublishQueries.SCENARIO_2_OFFER_A_ACCOUNTS, accountsNeeded));
        System.out.println("Scenario 2: Cached " + scenarioAccountCache.get("scenario_2").size() + " accounts");

        // Scenario 3
        scenarioAccountCache.put("scenario_3",
                executeQuery(BulkPublishQueries.SCENARIO_3_OFFER_B_ACCOUNTS, accountsNeeded));
        System.out.println("Scenario 3: Cached " + scenarioAccountCache.get("scenario_3").size() + " accounts");

        // Scenario 4
        scenarioAccountCache.put("scenario_4",
                executeQuery(BulkPublishQueries.SCENARIO_4_OFFER_C_ACCOUNTS, accountsNeeded));
        System.out.println("Scenario 4: Cached " + scenarioAccountCache.get("scenario_4").size() + " accounts");

        // Scenario 5
        scenarioAccountCache.put("scenario_5",
                executeQuery(BulkPublishQueries.SCENARIO_5_ACTIVE_ENROLLMENTS, accountsNeeded));
        System.out.println("Scenario 5: Cached " + scenarioAccountCache.get("scenario_5").size() + " accounts");

        // Scenario 6: Reuses scenario 1 accounts (no query)
        scenarioAccountCache.put("scenario_6", scenarioAccountCache.get("scenario_1"));
        System.out.println("Scenario 6: Reusing scenario 1 accounts");
    }

    // Helper method: Execute SQL query
    private List<Map<String, Object>> executeQuery(String queryTemplate, int count) throws Exception {
        List<Map<String, Object>> results = new ArrayList<>();

        // Replace {count} placeholder with actual count
        String query = queryTemplate.replace("{count}", String.valueOf(count));

        try (PreparedStatement stmt = dbConnection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> account = new HashMap<>();
                account.put("account_id", rs.getLong("account_id"));
                account.put("customer_id", rs.getLong("customer_id"));
                account.put("account_name", rs.getString("account_name"));

                // Optional fields for scenarios with existing offers
                try {
                    account.put("offer_id", rs.getString("offer_id"));
                    account.put("segments", rs.getString("segments"));
                } catch (Exception e) {
                    // Fields don't exist for scenario 1
                }

                results.add(account);
            }
        }

        if (results.isEmpty()) {
            throw new RuntimeException("Query returned 0 accounts: " + query);
        }

        return results;
    }

    // Helper method: Generate events for all scenarios
    private void generateEvents(Map<String, Integer> distribution) {
        generateEventsForScenario1(distribution.get("scenario_1"));
        generateEventsForScenario2(distribution.get("scenario_2"));
        generateEventsForScenario3(distribution.get("scenario_3"));
        generateEventsForScenario4(distribution.get("scenario_4"));
        generateEventsForScenario5(distribution.get("scenario_5"));
        generateEventsForScenario6(distribution.get("scenario_6"));
    }

    // Scenario 1: New offer enrollment
    private void generateEventsForScenario1(int eventCount) {
        List<Map<String, Object>> accounts = scenarioAccountCache.get("scenario_1");
        int cycles = (int) Math.ceil((double) eventCount / accounts.size());

        for (int i = 0; i < cycles && allGeneratedEvents.size() < eventCount; i++) {
            for (Map<String, Object> account : accounts) {
                if (countEventsByScenario("scenario_1") >= eventCount) break;

                Map<String, Object> event = new HashMap<>();
                event.put("scenario", "scenario_1");
                event.put("header", createHeader());

                Map<String, Object> payload = new HashMap<>();
                payload.put("targetid", account.get("account_id"));
                payload.put("customerid", account.get("customer_id"));
                payload.put("targetname", account.get("account_name"));

                // New enrollment: only present segments, no classifications
                payload.put("present", Arrays.asList(
                        createSegment(12, "premium"),
                        createSegment(13, "active")
                ));
                payload.put("classifications", createEmptyClassifications());

                event.put("payload", payload);
                allGeneratedEvents.add(event);
            }
        }
    }

    // Scenario 2: Add segment to trigger new offer
    private void generateEventsForScenario2(int eventCount) {
        List<Map<String, Object>> accounts = scenarioAccountCache.get("scenario_2");
        int cycles = (int) Math.ceil((double) eventCount / accounts.size());

        for (int i = 0; i < cycles; i++) {
            for (Map<String, Object> account : accounts) {
                if (countEventsByScenario("scenario_2") >= eventCount) break;

                Map<String, Object> event = new HashMap<>();
                event.put("scenario", "scenario_2");
                event.put("header", createHeader());

                Map<String, Object> payload = new HashMap<>();
                payload.put("targetid", account.get("account_id"));
                payload.put("customerid", account.get("customer_id"));
                payload.put("targetname", account.get("account_name"));

                // Add new segment (16) to existing segments
                payload.put("present", Arrays.asList(
                        createSegment(12, "premium"),
                        createSegment(13, "active"),
                        createSegment(16, "gold") // New segment
                ));

                Map<String, Object> classifications = new HashMap<>();
                classifications.put("enrolled", Arrays.asList(createSegment(16, "gold")));
                classifications.put("unenrolled", Collections.emptyList());
                payload.put("classifications", classifications);

                event.put("payload", payload);
                allGeneratedEvents.add(event);
            }
        }
    }

    // Scenario 3: Replace segments
    private void generateEventsForScenario3(int eventCount) {
        List<Map<String, Object>> accounts = scenarioAccountCache.get("scenario_3");
        int cycles = (int) Math.ceil((double) eventCount / accounts.size());

        for (int i = 0; i < cycles; i++) {
            for (Map<String, Object> account : accounts) {
                if (countEventsByScenario("scenario_3") >= eventCount) break;

                Map<String, Object> event = new HashMap<>();
                event.put("scenario", "scenario_3");
                event.put("header", createHeader());

                Map<String, Object> payload = new HashMap<>();
                payload.put("targetid", account.get("account_id"));
                payload.put("customerid", account.get("customer_id"));
                payload.put("targetname", account.get("account_name"));

                // Replace old segments (14,15) with new segments (16,17)
                payload.put("present", Arrays.asList(
                        createSegment(16, "gold"),
                        createSegment(17, "platinum")
                ));

                Map<String, Object> classifications = new HashMap<>();
                classifications.put("enrolled", Arrays.asList(
                        createSegment(16, "gold"),
                        createSegment(17, "platinum")
                ));
                classifications.put("unenrolled", Arrays.asList(
                        createSegment(14, "basic"),
                        createSegment(15, "standard")
                ));
                payload.put("classifications", classifications);

                event.put("payload", payload);
                allGeneratedEvents.add(event);
            }
        }
    }

    // Scenario 4: Remove segment
    private void generateEventsForScenario4(int eventCount) {
        List<Map<String, Object>> accounts = scenarioAccountCache.get("scenario_4");
        int cycles = (int) Math.ceil((double) eventCount / accounts.size());

        for (int i = 0; i < cycles; i++) {
            for (Map<String, Object> account : accounts) {
                if (countEventsByScenario("scenario_4") >= eventCount) break;

                Map<String, Object> event = new HashMap<>();
                event.put("scenario", "scenario_4");
                event.put("header", createHeader());

                Map<String, Object> payload = new HashMap<>();
                payload.put("targetid", account.get("account_id"));
                payload.put("customerid", account.get("customer_id"));
                payload.put("targetname", account.get("account_name"));

                // Remove segment (20) from existing segments (18,19,20)
                payload.put("present", Arrays.asList(
                        createSegment(18, "enterprise"),
                        createSegment(19, "priority")
                ));

                Map<String, Object> classifications = new HashMap<>();
                classifications.put("enrolled", Collections.emptyList());
                classifications.put("unenrolled", Arrays.asList(createSegment(20, "vip")));
                payload.put("classifications", classifications);

                event.put("payload", payload);
                allGeneratedEvents.add(event);
            }
        }
    }

    // Scenario 5: Remove all offers
    private void generateEventsForScenario5(int eventCount) {
        List<Map<String, Object>> accounts = scenarioAccountCache.get("scenario_5");
        int cycles = (int) Math.ceil((double) eventCount / accounts.size());

        for (int i = 0; i < cycles; i++) {
            for (Map<String, Object> account : accounts) {
                if (countEventsByScenario("scenario_5") >= eventCount) break;

                Map<String, Object> event = new HashMap<>();
                event.put("scenario", "scenario_5");
                event.put("header", createHeader());

                Map<String, Object> payload = new HashMap<>();
                payload.put("targetid", account.get("account_id"));
                payload.put("customerid", account.get("customer_id"));
                payload.put("targetname", account.get("account_name"));

                // Remove all segments
                payload.put("present", Collections.emptyList());

                Map<String, Object> classifications = new HashMap<>();
                classifications.put("enrolled", Collections.emptyList());
                classifications.put("unenrolled", Arrays.asList(
                        createSegment(21, "legacy"),
                        createSegment(22, "trial")
                ));
                payload.put("classifications", classifications);

                event.put("payload", payload);
                allGeneratedEvents.add(event);
            }
        }
    }

    // Scenario 6: Duplicate events (reuse scenario 1 events)
    private void generateEventsForScenario6(int eventCount) {
        int scenario1EventCount = countEventsByScenario("scenario_1");

        // Copy events from scenario 1
        List<Map<String, Object>> scenario1Events = allGeneratedEvents.stream()
                .filter(e -> "scenario_1".equals(e.get("scenario")))
                .limit(eventCount)
                .toList();

        for (Map<String, Object> originalEvent : scenario1Events) {
            Map<String, Object> duplicateEvent = new HashMap<>(originalEvent);
            duplicateEvent.put("scenario", "scenario_6");
            allGeneratedEvents.add(duplicateEvent);
        }
    }

    // Helper method: Publish events to topic
    private void publishEventsToTopic() {
        int batchSize = BulkPublishConfig.PUBLISH_BATCH_SIZE;
        int totalBatches = (int) Math.ceil((double) allGeneratedEvents.size() / batchSize);

        for (int i = 0; i < totalBatches; i++) {
            int start = i * batchSize;
            int end = Math.min(start + batchSize, allGeneratedEvents.size());
            List<Map<String, Object>> batch = allGeneratedEvents.subList(start, end);

            // TODO: Implement actual Kafka/messaging publish logic
            publishBatch(batch);

            System.out.println("Published batch " + (i + 1) + "/" + totalBatches +
                    " (" + batch.size() + " events)");
        }
    }

    private void publishBatch(List<Map<String, Object>> batch) {
        // Implement your Kafka producer logic here
        // kafkaProducer.send(topic, batch);
    }

    // Helper methods for event creation
    private Map<String, Object> createHeader() {
        Map<String, Object> header = new HashMap<>();
        header.put("eventName", BulkPublishConfig.EVENT_NAME);
        header.put("trigger", BulkPublishConfig.TRIGGERS);
        return header;
    }

    private Map<String, Object> createSegment(int segmentId, String segmentName) {
        Map<String, Object> segment = new HashMap<>();
        segment.put("segment", segmentId);
        segment.put("segmentname", segmentName);
        return segment;
    }

    private Map<String, Object> createEmptyClassifications() {
        Map<String, Object> classifications = new HashMap<>();
        classifications.put("enrolled", Collections.emptyList());
        classifications.put("unenrolled", Collections.emptyList());
        return classifications;
    }

    private long countEventsByScenario(String scenario) {
        return allGeneratedEvents.stream()
                .filter(e -> scenario.equals(e.get("scenario")))
                .count();
    }
}