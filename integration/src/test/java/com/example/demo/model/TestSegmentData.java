package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a test segment for integration testing
 * Maps to the segment objects in Kafka message payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSegmentData {

    private Integer segment;
    private String segmentName;

    /**
     * Builder convenience method for fluent creation
     */
    public static TestSegmentData of(Integer segment, String segmentName) {
        return TestSegmentData.builder()
                .segment(segment)
                .segmentName(segmentName)
                .build();
    }

    @Override
    public String toString() {
        return String.format("Segment{id=%d, name='%s'}", segment, segmentName);
    }
}