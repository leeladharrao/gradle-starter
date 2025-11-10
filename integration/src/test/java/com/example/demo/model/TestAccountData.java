package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents test account data for integration testing
 * Maps to the account record in PostgreSQL and expected in DB2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestAccountData {

    private Integer targetId;
    private String targetName;
    private String ttpId;

    @Builder.Default
    private List<TestSegmentData> presentSegments = new ArrayList<>();

    @Builder.Default
    private List<TestSegmentData> enrolledSegments = new ArrayList<>();

    @Builder.Default
    private List<TestSegmentData> unenrolledSegments = new ArrayList<>();

    /**
     * Add a segment to present segments
     */
    public TestAccountData addPresentSegment(TestSegmentData segment) {
        this.presentSegments.add(segment);
        return this;
    }

    /**
     * Add multiple present segments
     */
    public TestAccountData addPresentSegments(List<TestSegmentData> segments) {
        this.presentSegments.addAll(segments);
        return this;
    }

    /**
     * Add a segment to enrolled segments
     */
    public TestAccountData addEnrolledSegment(TestSegmentData segment) {
        this.enrolledSegments.add(segment);
        return this;
    }

    /**
     * Add multiple enrolled segments
     */
    public TestAccountData addEnrolledSegments(List<TestSegmentData> segments) {
        this.enrolledSegments.addAll(segments);
        return this;
    }

    /**
     * Add a segment to unenrolled segments
     */
    public TestAccountData addUnenrolledSegment(TestSegmentData segment) {
        this.unenrolledSegments.add(segment);
        return this;
    }

    /**
     * Add multiple unenrolled segments
     */
    public TestAccountData addUnenrolledSegments(List<TestSegmentData> segments) {
        this.unenrolledSegments.addAll(segments);
        return this;
    }

    /**
     * Check if account has TTPID generated
     */
    public boolean hasTtpId() {
        return ttpId != null && !ttpId.isEmpty();
    }

    /**
     * Get total number of segments (present + enrolled + unenrolled)
     */
    public int getTotalSegmentCount() {
        return presentSegments.size() + enrolledSegments.size() + unenrolledSegments.size();
    }

    @Override
    public String toString() {
        return String.format(
                "Account{targetId=%d, targetName='%s', ttpId='%s', " +
                        "present=%d, enrolled=%d, unenrolled=%d}",
                targetId, targetName, ttpId,
                presentSegments.size(), enrolledSegments.size(), unenrolledSegments.size()
        );
    }
}