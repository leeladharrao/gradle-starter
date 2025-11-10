package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents expected results for test verification
 * Used to validate actual results from PostgreSQL and DB2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpectedResult {

    /**
     * Expected target ID
     */
    private Integer expectedTargetId;

    /**
     * Expected target name
     */
    private String expectedTargetName;

    /**
     * Expected TTPID pattern (e.g., "TTP_[A-Z0-9]{8}")
     */
    private String ttpIdPattern;

    /**
     * Expected present segments
     */
    @Builder.Default
    private List<TestSegmentData> expectedPresentSegments = new ArrayList<>();

    /**
     * Expected enrolled segments
     */
    @Builder.Default
    private List<TestSegmentData> expectedEnrolledSegments = new ArrayList<>();

    /**
     * Expected unenrolled segments
     */
    @Builder.Default
    private List<TestSegmentData> expectedUnenrolledSegments = new ArrayList<>();

    /**
     * Flag to check if TTPID should be generated
     */
    @Builder.Default
    private boolean shouldHaveTtpId = true;

    /**
     * Flag to check if record should exist in DB2
     */
    @Builder.Default
    private boolean shouldExistInDb2 = true;

    /**
     * Add expected present segment
     */
    public ExpectedResult addExpectedPresentSegment(TestSegmentData segment) {
        this.expectedPresentSegments.add(segment);
        return this;
    }

    /**
     * Add expected enrolled segment
     */
    public ExpectedResult addExpectedEnrolledSegment(TestSegmentData segment) {
        this.expectedEnrolledSegments.add(segment);
        return this;
    }

    /**
     * Add expected unenrolled segment
     */
    public ExpectedResult addExpectedUnenrolledSegment(TestSegmentData segment) {
        this.expectedUnenrolledSegments.add(segment);
        return this;
    }

    /**
     * Validate TTPID format
     * Expected format: TTP_[A-Z0-9]{8}
     */
    public boolean isValidTtpIdFormat(String ttpId) {
        if (ttpId == null || ttpId.isEmpty()) {
            return false;
        }
        return ttpId.matches("TTP_[A-Z0-9]{8}");
    }

    /**
     * Get total expected segment count
     */
    public int getTotalExpectedSegmentCount() {
        return expectedPresentSegments.size() +
                expectedEnrolledSegments.size() +
                expectedUnenrolledSegments.size();
    }

    /**
     * Check if actual account matches expected results
     */
    public boolean matches(TestAccountData actual) {
        if (actual == null) {
            return false;
        }

        // Check target ID
        if (!expectedTargetId.equals(actual.getTargetId())) {
            return false;
        }

        // Check target name
        if (!expectedTargetName.equals(actual.getTargetName())) {
            return false;
        }

        // Check TTPID if required
        if (shouldHaveTtpId) {
            if (!isValidTtpIdFormat(actual.getTtpId())) {
                return false;
            }
        }

        // Check present segments count
        if (expectedPresentSegments.size() != actual.getPresentSegments().size()) {
            return false;
        }

        // Check enrolled segments count
        if (expectedEnrolledSegments.size() != actual.getEnrolledSegments().size()) {
            return false;
        }

        // Check unenrolled segments count
        if (expectedUnenrolledSegments.size() != actual.getUnenrolledSegments().size()) {
            return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return String.format(
                "ExpectedResult{targetId=%d, targetName='%s', ttpIdPattern='%s', " +
                        "present=%d, enrolled=%d, unenrolled=%d, shouldHaveTtpId=%b}",
                expectedTargetId, expectedTargetName, ttpIdPattern,
                expectedPresentSegments.size(), expectedEnrolledSegments.size(),
                expectedUnenrolledSegments.size(), shouldHaveTtpId
        );
    }
}