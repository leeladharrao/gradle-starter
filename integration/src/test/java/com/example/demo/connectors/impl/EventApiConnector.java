package com.example.demo.connectors.impl;

import com.example.demo.connectors.IEventApiConnector;
import com.example.demo.model.performance.EventRequest;
import com.example.demo.model.performance.EventResponse;
import com.example.demo.utils.LoggerUtil;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EventApiConnector implements IEventApiConnector {

    @Value("${performance.api.baseUrl:http://application-creative-mapping:8080}")
    private String baseUrl;

    @Value("${performance.api.token:test-token-123}")
    private String authToken;

    private static final String EVENTS_ENDPOINT = "/api/events";

    @Override
    public EventResponse publishEvent(EventRequest request) {
        LoggerUtil.info("Publishing event: {} for target: {}", request.getEventId(), request.getTargetId());

        long startTime = System.currentTimeMillis();
        
        try {
            RequestSpecification requestSpec = RestAssured.given()
                    .baseUri(baseUrl)
                    .contentType(ContentType.JSON)
                    .header("Authorization", "Bearer " + authToken)
                    .body(request);

            Response response = requestSpec.post(EVENTS_ENDPOINT);
            
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;

            boolean isSuccess = response.getStatusCode() >= 200 && response.getStatusCode() < 300;

            EventResponse eventResponse = EventResponse.builder()
                    .statusCode(response.getStatusCode())
                    .responseBody(response.getBody().asString())
                    .responseTimeMs(responseTime)
                    .success(isSuccess)
                    .build();

            if (isSuccess) {
                LoggerUtil.info("Event {} published successfully in {}ms", request.getEventId(), responseTime);
            } else {
                LoggerUtil.warn("Event {} failed with status {}: {}", 
                        request.getEventId(), response.getStatusCode(), response.getBody().asString());
            }

            return eventResponse;

        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            LoggerUtil.error("Error publishing event {}: {}", request.getEventId(), e.getMessage());
            
            return EventResponse.builder()
                    .statusCode(500)
                    .responseBody("Error: " + e.getMessage())
                    .responseTimeMs(endTime - startTime)
                    .success(false)
                    .build();
        }
    }

    @Override
    public List<EventResponse> publishEvents(List<EventRequest> requests) {
        LoggerUtil.info("Publishing {} events in batch", requests.size());
        
        List<EventResponse> responses = new ArrayList<>();
        
        for (EventRequest request : requests) {
            EventResponse response = publishEvent(request);
            responses.add(response);
        }
        
        long successCount = responses.stream().filter(EventResponse::isSuccess).count();
        LoggerUtil.info("Batch complete: {}/{} events published successfully", successCount, requests.size());
        
        return responses;
    }

    @Override
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        LoggerUtil.info("API base URL set to: {}", baseUrl);
    }

    @Override
    public void setAuthToken(String token) {
        this.authToken = token;
        LoggerUtil.info("Auth token updated");
    }
}
