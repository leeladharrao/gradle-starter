package com.example.demo.builder.performance;

import com.example.demo.model.performance.EventRequest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EventRequestBuilder {
    private String eventId;
    private String targetType = "ACCOUNT";
    private Long targetId;
    private List<Integer> segments = new ArrayList<>();

    public EventRequestBuilder withEventId(String eventId) {
        this.eventId = eventId;
        return this;
    }

    public EventRequestBuilder withTargetType(String targetType) {
        this.targetType = targetType;
        return this;
    }

    public EventRequestBuilder withTargetId(Long targetId) {
        this.targetId = targetId;
        return this;
    }

    public EventRequestBuilder withSegments(List<Integer> segments) {
        this.segments = segments;
        return this;
    }

    public EventRequestBuilder withSegments(String segmentsStr) {
        this.segments = Arrays.stream(segmentsStr.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        return this;
    }

    public EventRequestBuilder addSegment(Integer segment) {
        this.segments.add(segment);
        return this;
    }

    public EventRequest build() {
        if (eventId == null || eventId.isEmpty()) {
            throw new IllegalStateException("Event ID must be set");
        }
        if (targetId == null) {
            throw new IllegalStateException("Target ID must be set");
        }
        if (segments.isEmpty()) {
            throw new IllegalStateException("At least one segment must be provided");
        }

        return EventRequest.builder()
                .eventId(eventId)
                .targetType(targetType)
                .targetId(targetId)
                .segments(segments)
                .build();
    }

    public static EventRequestBuilder create() {
        return new EventRequestBuilder();
    }
}
