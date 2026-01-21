package com.example.demo.stepdef.performance;

import com.example.demo.builder.performance.EventRequestBuilder;
import com.example.demo.connectors.IEventApiConnector;
import com.example.demo.context.PerformanceContext;
import com.example.demo.model.performance.EventRequest;
import com.example.demo.model.performance.EventResponse;
import com.example.demo.utils.LoggerUtil;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@Component
public class PerformanceStepDefinitions {

    @Autowired
    private PerformanceContext performanceContext;

    @Autowired
    private IEventApiConnector eventApiConnector;

    @Given("account {long} has enrolled offers {string}")
    public void accountHasEnrolledOffers(Long accountId, String offersStr) {
        LoggerUtil.testStep("Setting up account {} with existing offers: {}", accountId, offersStr);
        
        performanceContext.setAccountId(accountId);
        
        List<Integer> offers = Arrays.stream(offersStr.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        
        performanceContext.setExistingOffers(offers);
        
        LoggerUtil.info("Account {} configured with {} existing offers", accountId, offers.size());
    }

    @When("I publish {int} events to the API with segments {string}")
    public void publishEventsToApi(int eventCount, String segmentsStr) {
        LoggerUtil.testStep("Publishing {} events with segments: {}", eventCount, segmentsStr);
        
        performanceContext.setEventCount(eventCount);
        
        List<Integer> segments = Arrays.stream(segmentsStr.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        
        performanceContext.setSegments(segments);
        
        List<EventRequest> requests = new ArrayList<>();
        
        // Generate event requests
        for (int i = 0; i < eventCount; i++) {
            String eventId = String.format("evt-%d-%06d", 
                    performanceContext.getAccountId(), 
                    100000 + i);
            
            EventRequest request = EventRequestBuilder.create()
                    .withEventId(eventId)
                    .withTargetType("ACCOUNT")
                    .withTargetId(performanceContext.getAccountId())
                    .withSegments(segments)
                    .build();
            
            requests.add(request);
        }
        
        performanceContext.setPublishedRequests(requests);
        
        LoggerUtil.info("Generated {} event requests", requests.size());
        
        // Publish events
        long startTime = System.currentTimeMillis();
        List<EventResponse> responses = eventApiConnector.publishEvents(requests);
        long totalTime = System.currentTimeMillis() - startTime;
        
        performanceContext.setPublishedResponses(responses);
        
        // Log performance metrics
        LoggerUtil.info("=== Performance Metrics ===");
        LoggerUtil.info("Total Events: {}", eventCount);
        LoggerUtil.info("Successful: {}", performanceContext.getSuccessCount());
        LoggerUtil.info("Failed: {}", performanceContext.getFailureCount());
        LoggerUtil.info("Total Time: {}ms", totalTime);
        LoggerUtil.info("Average Response Time: {:.2f}ms", performanceContext.getAverageResponseTime());
        LoggerUtil.info("Min Response Time: {}ms", performanceContext.getMinResponseTime());
        LoggerUtil.info("Max Response Time: {}ms", performanceContext.getMaxResponseTime());
        LoggerUtil.info("Throughput: {:.2f} events/sec", (eventCount * 1000.0) / totalTime);
        LoggerUtil.info("===========================");
    }

    @Then("all events should be successfully published")
    public void allEventsShouldBeSuccessfullyPublished() {
        LoggerUtil.testStep("Validating all events were published successfully");
        
        long successCount = performanceContext.getSuccessCount();
        long failureCount = performanceContext.getFailureCount();
        int totalEvents = performanceContext.getEventCount();
        
        LoggerUtil.info("Validation: {}/{} events successful", successCount, totalEvents);
        
        assertThat(successCount)
                .as("All events should be published successfully")
                .isEqualTo(totalEvents);
        
        assertThat(failureCount)
                .as("No events should fail")
                .isEqualTo(0);
        
        // Verify all responses have valid status codes
        List<EventResponse> responses = performanceContext.getPublishedResponses();
        
        for (int i = 0; i < responses.size(); i++) {
            EventResponse response = responses.get(i);
            assertThat(response.getStatusCode())
                    .as("Event %d should have 2xx status code", i)
                    .isBetween(200, 299);
        }
        
        LoggerUtil.info("All {} events validated successfully", totalEvents);
    }
}
