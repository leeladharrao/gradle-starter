package com.example.demo.validator;


import com.example.demo.model.segment.Segment;
import com.example.demo.utils.LoggerUtil;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SegmentValidator {

    public boolean validateSegmentsExist(List<Segment> currentSegments, Set<Integer> requiredSegmentIds) {
        LoggerUtil.testStep("Validating required segments exist");
        Set<Integer> currentSegmentIds = currentSegments.stream()
                .map(Segment::getSegmentId)
                .collect(Collectors.toSet());

        LoggerUtil.info("Current segments: {}", currentSegmentIds);
        LoggerUtil.info("Required segments: {}", requiredSegmentIds);

        boolean valid = currentSegmentIds.containsAll(requiredSegmentIds);
        if (valid) {
            LoggerUtil.info("Segment validation PASSED");
        } else {
            Set<Integer> missing = new java.util.HashSet<>(requiredSegmentIds);
            missing.removeAll(currentSegmentIds);
            LoggerUtil.info("Segment validation FAILED - missing segments: {}", missing);
        }
        return valid;
    }

    public boolean validateSegmentCount(List<Segment> currentSegments, int expectedCount) {
        LoggerUtil.testStep("Validating segment count");
        LoggerUtil.info("Current segment count: {}, Expected count: {}", currentSegments.size(), expectedCount);

        boolean valid = currentSegments.size() == expectedCount;
        if (valid) {
            LoggerUtil.info("Segment count validation PASSED");
        } else {
            LoggerUtil.info("Segment count validation FAILED");
        }
        return valid;
    }

    public boolean validateClassifiedSegmentsMatch(Set<Integer> classifiedSegments, List<Integer> expectedSegments) {
        LoggerUtil.testStep("Validating classified segments match expected");
        Set<Integer> expectedSet = new java.util.HashSet<>(expectedSegments);

        LoggerUtil.info("Classified segments: {}", classifiedSegments);
        LoggerUtil.info("Expected segments: {}", expectedSet);

        boolean valid = classifiedSegments.equals(expectedSet);
        if (valid) {
            LoggerUtil.info("Classified segments validation PASSED");
        } else {
            LoggerUtil.info("Classified segments validation FAILED");
        }
        return valid;
    }
}
