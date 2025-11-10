package com.example.demo.utils;

import com.example.demo.model.TestAccountData;
import com.example.demo.model.TestSegmentData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for generating test data
 * Provides methods to create test accounts, segments, and other test data
 */
@Component
@Slf4j
public class TestDataGenerator {

    private static final Random RANDOM = new Random();
    private static final String[] SEGMENT_NAME_PREFIXES = {"Segment", "Category", "Group", "Type"};
    private static final String[] TARGET_NAME_PREFIXES = {"Account", "Target", "Entity", "Record"};

    /**
     * Generate a unique target ID for testing
     * Format: targetid_<timestamp>_<random>
     */
    public Integer generateTargetId() {
        long timestamp = System.currentTimeMillis();
        int random = RANDOM.nextInt(10000);
        int targetId = (int) ((timestamp % 1000000) + random);
        log.debug("Generated target ID: {}", targetId);
        return targetId;
    }

    /**
     * Generate a target name
     * Format: <prefix>_<uuid>
     */
    public String generateTargetName() {
        String prefix = TARGET_NAME_PREFIXES[RANDOM.nextInt(TARGET_NAME_PREFIXES.length)];
        String name = prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
        log.debug("Generated target name: {}", name);
        return name;
    }

    /**
     * Generate a TTPID in the expected format
     * Format: TTP_<8 random alphanumeric characters>
     */
    public String generateTtpId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder ttpId = new StringBuilder("TTP_");
        for (int i = 0; i < 8; i++) {
            ttpId.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        log.debug("Generated TTPID: {}", ttpId);
        return ttpId.toString();
    }

    /**
     * Generate a single test segment
     */
    public TestSegmentData generateSegment(Integer segmentNumber) {
        String segmentName = SEGMENT_NAME_PREFIXES[RANDOM.nextInt(SEGMENT_NAME_PREFIXES.length)]
                + "_" + segmentNumber;
        TestSegmentData segment = TestSegmentData.of(segmentNumber, segmentName);
        log.debug("Generated segment: {}", segment);
        return segment;
    }

    /**
     * Generate multiple test segments
     */
    public List<TestSegmentData> generateSegments(Integer count, Integer startNumber) {
        List<TestSegmentData> segments = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            segments.add(generateSegment(startNumber + i));
        }
        log.debug("Generated {} segments", count);
        return segments;
    }

    /**
     * Generate a complete test account with segments
     */
    public TestAccountData generateCompleteAccount(
            Integer targetId,
            String targetName,
            Integer presentSegmentCount,
            Integer enrolledSegmentCount,
            Integer unenrolledSegmentCount) {

        List<TestSegmentData> presentSegments = generateSegments(presentSegmentCount, 10);
        List<TestSegmentData> enrolledSegments = generateSegments(enrolledSegmentCount, 100);
        List<TestSegmentData> unenrolledSegments = generateSegments(unenrolledSegmentCount, 200);

        TestAccountData account = TestAccountData.builder()
                .targetId(targetId)
                .targetName(targetName)
                .presentSegments(presentSegments)
                .enrolledSegments(enrolledSegments)
                .unenrolledSegments(unenrolledSegments)
                .build();

        log.info("Generated complete account: {}", account);
        return account;
    }

    /**
     * Generate a default test account with predefined segments
     */
    public TestAccountData generateDefaultTestAccount() {
        Integer targetId = generateTargetId();
        String targetName = generateTargetName();
        return generateCompleteAccount(targetId, targetName, 2, 1, 1);
    }

    /**
     * Generate a minimal test account (for quick tests)
     */
    public TestAccountData generateMinimalTestAccount() {
        Integer targetId = generateTargetId();
        String targetName = generateTargetName();
        return generateCompleteAccount(targetId, targetName, 1, 0, 0);
    }

    /**
     * Generate a complex test account with many segments
     */
    public TestAccountData generateComplexTestAccount() {
        Integer targetId = generateTargetId();
        String targetName = generateTargetName();
        return generateCompleteAccount(targetId, targetName, 5, 3, 2);
    }

    /**
     * Clone an account (useful for comparisons)
     */
    public TestAccountData cloneAccount(TestAccountData original) {
        return TestAccountData.builder()
                .targetId(original.getTargetId())
                .targetName(original.getTargetName())
                .ttpId(original.getTtpId())
                .presentSegments(new ArrayList<>(original.getPresentSegments()))
                .enrolledSegments(new ArrayList<>(original.getEnrolledSegments()))
                .unenrolledSegments(new ArrayList<>(original.getUnenrolledSegments()))
                .build();
    }

    /**
     * Generate a random string of specified length
     */
    public String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < length; i++) {
            result.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return result.toString();
    }

    /**
     * Generate correlation ID for tracking
     * Format: corr_<uuid>
     */
    public String generateCorrelationId() {
        String correlationId = "corr_" + UUID.randomUUID().toString().substring(0, 12);
        log.debug("Generated correlation ID: {}", correlationId);
        return correlationId;
    }

    /**
     * Generate event trigger type
     */
    public String generateEventTrigger() {
        String[] triggers = {"Batch", "API", "Schedule", "Manual"};
        return triggers[RANDOM.nextInt(triggers.length)];
    }

    /**
     * Get current timestamp in milliseconds
     */
    public Long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Generate test account from provided parameters
     * Flexible method to create accounts with specific values
     */
    public TestAccountData generateAccountFromParams(
            Integer targetId,
            String targetName,
            List<Integer> presentSegmentIds,
            List<Integer> enrolledSegmentIds,
            List<Integer> unenrolledSegmentIds) {

        TestAccountData account = TestAccountData.builder()
                .targetId(targetId)
                .targetName(targetName)
                .build();

        if (presentSegmentIds != null) {
            presentSegmentIds.forEach(id -> account.addPresentSegment(generateSegment(id)));
        }

        if (enrolledSegmentIds != null) {
            enrolledSegmentIds.forEach(id -> account.addEnrolledSegment(generateSegment(id)));
        }

        if (unenrolledSegmentIds != null) {
            unenrolledSegmentIds.forEach(id -> account.addUnenrolledSegment(generateSegment(id)));
        }

        log.info("Generated account from params: {}", account);
        return account;
    }
}