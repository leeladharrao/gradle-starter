package com.example.demo.context;

import com.example.demo.model.performance.EventRequest;
import com.example.demo.model.performance.EventResponse;
import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ScenarioScope
public class PerformanceContext {
    
    private Long accountId;
    private List<Integer> existingOffers;
    private List<Integer> segments;
    private int eventCount;
    private List<EventRequest> publishedRequests;
    private List<EventResponse> publishedResponses;

    public PerformanceContext() {
        this.existingOffers = new ArrayList<>();
        this.segments = new ArrayList<>();
        this.publishedRequests = new ArrayList<>();
        this.publishedResponses = new ArrayList<>();
    }

    // Account ID
    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    // Existing Offers
    public List<Integer> getExistingOffers() {
        return existingOffers;
    }

    public void setExistingOffers(List<Integer> existingOffers) {
        this.existingOffers = existingOffers;
    }

    public void addExistingOffer(Integer offerId) {
        this.existingOffers.add(offerId);
    }

    // Segments
    public List<Integer> getSegments() {
        return segments;
    }

    public void setSegments(List<Integer> segments) {
        this.segments = segments;
    }

    public void addSegment(Integer segment) {
        this.segments.add(segment);
    }

    // Event Count
    public int getEventCount() {
        return eventCount;
    }

    public void setEventCount(int eventCount) {
        this.eventCount = eventCount;
    }

    // Published Requests
    public List<EventRequest> getPublishedRequests() {
        return publishedRequests;
    }

    public void setPublishedRequests(List<EventRequest> publishedRequests) {
        this.publishedRequests = publishedRequests;
    }

    public void addPublishedRequest(EventRequest request) {
        this.publishedRequests.add(request);
    }

    // Published Responses
    public List<EventResponse> getPublishedResponses() {
        return publishedResponses;
    }

    public void setPublishedResponses(List<EventResponse> publishedResponses) {
        this.publishedResponses = publishedResponses;
    }

    public void addPublishedResponse(EventResponse response) {
        this.publishedResponses.add(response);
    }

    // Metrics
    public long getSuccessCount() {
        return publishedResponses.stream()
                .filter(EventResponse::isSuccess)
                .count();
    }

    public long getFailureCount() {
        return publishedResponses.stream()
                .filter(r -> !r.isSuccess())
                .count();
    }

    public double getAverageResponseTime() {
        return publishedResponses.stream()
                .mapToLong(EventResponse::getResponseTimeMs)
                .average()
                .orElse(0.0);
    }

    public long getMaxResponseTime() {
        return publishedResponses.stream()
                .mapToLong(EventResponse::getResponseTimeMs)
                .max()
                .orElse(0L);
    }

    public long getMinResponseTime() {
        return publishedResponses.stream()
                .mapToLong(EventResponse::getResponseTimeMs)
                .min()
                .orElse(0L);
    }

    // Clear context
    public void clear() {
        accountId = null;
        existingOffers.clear();
        segments.clear();
        eventCount = 0;
        publishedRequests.clear();
        publishedResponses.clear();
    }
}
