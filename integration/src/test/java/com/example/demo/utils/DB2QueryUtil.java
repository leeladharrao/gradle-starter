package com.example.demo.utils;

import com.example.demo.model.TestAccountData;
import com.example.demo.model.TestSegmentData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for querying DB2 test database
 * Handles verification of synced account and segment data
 */
@Component
@Slf4j
public class DB2QueryUtil {

    private final javax.sql.DataSource db2DataSource;

    public DB2QueryUtil(DataSource db2DataSource) {
        this.db2DataSource = db2DataSource;
    }

    /**
     * Get account by targetId from DB2
     * This is the verification method - checks if account was synced from Kafka
     */
    public TestAccountData getAccountByTargetId(Integer targetId) {
        log.debug("Querying DB2 for account with targetId: {}", targetId);

        String query = """
            SELECT a.TARGETID, a.TARGETNAME, a.TTPID
            FROM TEST_SCHEMA.TARGET_ACCOUNTS a
            WHERE a.TARGETID = ?
            """;

        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                TestAccountData account = TestAccountData.builder()
                        .targetId(rs.getInt("TARGETID"))
                        .targetName(rs.getString("TARGETNAME"))
                        .ttpId(rs.getString("TTPID"))
                        .build();

                // Get segments for this account
                account.setPresentSegments(getPresentSegments(targetId));
                account.setEnrolledSegments(getEnrolledSegments(targetId));
                account.setUnenrolledSegments(getUnenrolledSegments(targetId));

                log.info("Account found in DB2: {}", account);
                return account;
            } else {
                log.warn("Account not found in DB2 with targetId: {}", targetId);
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to query account from DB2", e);
            throw new RuntimeException("Failed to query DB2 for account", e);
        }
    }

    /**
     * Get present segments for an account from DB2
     */
    private List<TestSegmentData> getPresentSegments(Integer targetId) {
        return getSegmentsByClassification(targetId, "PRESENT");
    }

    /**
     * Get enrolled segments for an account from DB2
     */
    private List<TestSegmentData> getEnrolledSegments(Integer targetId) {
        return getSegmentsByClassification(targetId, "ENROLLED");
    }

    /**
     * Get unenrolled segments for an account from DB2
     */
    private List<TestSegmentData> getUnenrolledSegments(Integer targetId) {
        return getSegmentsByClassification(targetId, "UNENROLLED");
    }

    /**
     * Get segments by classification from DB2
     */
    private List<TestSegmentData> getSegmentsByClassification(Integer targetId, String classification) {
        log.debug("Querying {} segments from DB2 for targetId: {}", classification, targetId);

        String query = """
            SELECT s.SEGMENT_ID, s.SEGMENT_NAME
            FROM TEST_SCHEMA.TARGET_ACCOUNT_SEGMENTS s
            WHERE s.TARGETID = ? AND s.CLASSIFICATION = ?
            ORDER BY s.SEGMENT_ID
            """;

        List<TestSegmentData> segments = new ArrayList<>();

        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            pstmt.setString(2, classification);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TestSegmentData segment = TestSegmentData.builder()
                        .segment(rs.getInt("SEGMENT_ID"))
                        .segmentName(rs.getString("SEGMENT_NAME"))
                        .build();
                segments.add(segment);
            }

            log.debug("Found {} {} segments in DB2", segments.size(), classification);
        } catch (Exception e) {
            log.error("Failed to query segments from DB2", e);
            throw new RuntimeException("Failed to query DB2 for segments", e);
        }

        return segments;
    }

    /**
     * Check if account exists in DB2
     */
    public boolean accountExists(Integer targetId) {
        log.debug("Checking if account exists in DB2: {}", targetId);

        String query = "SELECT 1 FROM TEST_SCHEMA.TARGET_ACCOUNTS WHERE TARGETID = ?";

        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (Exception e) {
            log.error("Failed to check if account exists in DB2", e);
            throw new RuntimeException("Failed to check account existence in DB2", e);
        }
    }

    /**
     * Check if account has TTPID in DB2
     */
    public boolean accountHasTtpId(Integer targetId) {
        log.debug("Checking if account has TTPID in DB2: {}", targetId);

        String query = """
            SELECT TTPID FROM TEST_SCHEMA.TARGET_ACCOUNTS 
            WHERE TARGETID = ? AND TTPID IS NOT NULL
            """;

        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (Exception e) {
            log.error("Failed to check TTPID in DB2", e);
            throw new RuntimeException("Failed to check TTPID in DB2", e);
        }
    }

    /**
     * Get TTPID for account from DB2
     */
    public String getTtpIdForAccount(Integer targetId) {
        log.debug("Getting TTPID from DB2 for targetId: {}", targetId);

        String query = """
            SELECT TTPID FROM TEST_SCHEMA.TARGET_ACCOUNTS 
            WHERE TARGETID = ?
            """;

        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String ttpId = rs.getString("TTPID");
                log.debug("TTPID found in DB2: {}", ttpId);
                return ttpId;
            } else {
                log.warn("No TTPID found in DB2 for targetId: {}", targetId);
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to get TTPID from DB2", e);
            throw new RuntimeException("Failed to get TTPID from DB2", e);
        }
    }

    /**
     * Count accounts in DB2
     */
    public int countAccounts() {
        log.debug("Counting accounts in DB2");

        String query = "SELECT COUNT(*) as COUNT FROM TEST_SCHEMA.TARGET_ACCOUNTS";

        try (Connection conn = db2DataSource.getConnection();
             var stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                int count = rs.getInt("COUNT");
                log.debug("Total accounts in DB2: {}", count);
                return count;
            }
        } catch (Exception e) {
            log.error("Failed to count accounts in DB2", e);
            throw new RuntimeException("Failed to count accounts in DB2", e);
        }

        return 0;
    }

    /**
     * Count segments for account in DB2
     */
    public int countSegmentsForAccount(Integer targetId) {
        log.debug("Counting segments for account in DB2: {}", targetId);

        String query = """
            SELECT COUNT(*) as COUNT FROM TEST_SCHEMA.TARGET_ACCOUNT_SEGMENTS 
            WHERE TARGETID = ?
            """;

        try (Connection conn = db2DataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt("COUNT");
                log.debug("Total segments for account in DB2: {}", count);
                return count;
            }
        } catch (Exception e) {
            log.error("Failed to count segments in DB2", e);
            throw new RuntimeException("Failed to count segments in DB2", e);
        }

        return 0;
    }

    /**
     * Delete account by targetId from DB2 (cascades to segments)
     */
    public void deleteAccount(Integer targetId) {
        log.info("Deleting account from DB2: {}", targetId);

        String deleteSegmentsQuery = """
            DELETE FROM TEST_SCHEMA.TARGET_ACCOUNT_SEGMENTS WHERE TARGETID = ?
            """;

        String deleteAccountQuery = """
            DELETE FROM TEST_SCHEMA.TARGET_ACCOUNTS WHERE TARGETID = ?
            """;

        try (Connection conn = db2DataSource.getConnection()) {
            conn.setAutoCommit(false);

            // Delete segments first
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSegmentsQuery)) {
                pstmt.setInt(1, targetId);
                int deletedSegments = pstmt.executeUpdate();
                log.debug("Deleted {} segments from DB2", deletedSegments);
            }

            // Then delete account
            try (PreparedStatement pstmt = conn.prepareStatement(deleteAccountQuery)) {
                pstmt.setInt(1, targetId);
                int deletedAccounts = pstmt.executeUpdate();
                log.debug("Deleted {} accounts from DB2", deletedAccounts);
            }

            conn.commit();
            log.info("Account deletion from DB2 completed successfully");

        } catch (Exception e) {
            log.error("Failed to delete account from DB2", e);
            throw new RuntimeException("Failed to delete account from DB2", e);
        }
    }

    /**
     * Truncate all test data from DB2
     */
    public void truncateTestData() {
        log.warn("Truncating all test data from DB2");

        try (Connection conn = db2DataSource.getConnection()) {
            conn.setAutoCommit(false);

            try (var stmt = conn.createStatement()) {
                stmt.execute("DELETE FROM TEST_SCHEMA.TARGET_ACCOUNT_SEGMENTS");
                stmt.execute("DELETE FROM TEST_SCHEMA.TARGET_ACCOUNTS");
                log.info("Test data truncated successfully from DB2");
            }

            conn.commit();

        } catch (Exception e) {
            log.error("Failed to truncate test data from DB2", e);
            throw new RuntimeException("Failed to truncate test data from DB2", e);
        }
    }

    /**
     * Get connection for custom queries
     */
    public Connection getConnection() throws Exception {
        return db2DataSource.getConnection();
    }

    /**
     * Test database connection
     */
    public void testConnection() throws Exception {
        try (Connection conn = db2DataSource.getConnection()) {
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery("SELECT 1 FROM SYSIBM.SYSDUMMY1");
            if (rs.next()) {
                log.info("DB2 connection test: SUCCESS");
            }
        }
    }
}