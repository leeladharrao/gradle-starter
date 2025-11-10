package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/**
 * Represents the complete Kafka message structure
 * Maps to the Avro schema for AccountEvent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaMessagePayload {

    @JsonProperty("header")
    private Header header;

    @JsonProperty("payload")
    private Payload payload;

    /**
     * Header section of Kafka message
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Header {

        @JsonProperty("eventName")
        private String eventName;

        @JsonProperty("trigger")
        private List<String> trigger;

        @Override
        public String toString() {
            return String.format("Header{eventName='%s', trigger=%s}", eventName, trigger);
        }
    }

    /**
     * Main payload section of Kafka message
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Payload {

        @JsonProperty("targetid")
        private Integer targetId;

        @JsonProperty("targetname")
        private String targetName;

        @JsonProperty("present")
        private List<Segment> present;

        @JsonProperty("classifications")
        private Classifications classifications;

        @Override
        public String toString() {
            return String.format(
                    "Payload{targetId=%d, targetName='%s', present=%d segments}",
                    targetId, targetName, present != null ? present.size() : 0
            );
        }
    }

    /**
     * Segment structure within payload
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Segment {

        @JsonProperty("segment")
        private Integer segment;

        @JsonProperty("segmentname")
        private String segmentName;

        @Override
        public String toString() {
            return String.format("Segment{id=%d, name='%s'}", segment, segmentName);
        }
    }

    /**
     * Classifications structure (enrolled/unenrolled segments)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Classifications {

        @JsonProperty("enrolled")
        private List<Segment> enrolled;

        @JsonProperty("unenrolled")
        private List<Segment> unenrolled;

        @Override
        public String toString() {
            return String.format(
                    "Classifications{enrolled=%d, unenrolled=%d}",
                    enrolled != null ? enrolled.size() : 0,
                    unenrolled != null ? unenrolled.size() : 0
            );
        }
    }

    @Override
    public String toString() {
        return String.format(
                "KafkaMessagePayload{header=%s, payload=%s}",
                header, payload
        );
    }
}