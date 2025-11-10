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
 * Utility class for querying PostgreSQL test database
 * Handles account and segment data retrieval and insertion
 */
@Component
@Slf4j
public class PostgresQueryUtil {

    private static final String POSTGRES_DS_NAME = "postgresDataSource";
    private final javax.sql.DataSource postgresDataSource;

    public PostgresQueryUtil(DataSource postgresDataSource) {
        this.postgresDataSource = postgresDataSource;
    }

    /**
     * Get account by targetId from PostgreSQL
     */
    public TestAccountData getAccountByTargetId(Integer targetId) {
        log.debug("Querying PostgreSQL for account with targetId: {}", targetId);

        String query = """
            SELECT a.targetid, a.targetname, a.ttpid
            FROM test_schema.accounts a
            WHERE a.targetid = ?
            """;

        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                TestAccountData account = TestAccountData.builder()
                        .targetId(rs.getInt("targetid"))
                        .targetName(rs.getString("targetname"))
                        .ttpId(rs.getString("ttpid"))
                        .build();

                // Get segments for this account
                account.setPresentSegments(getPresentSegments(targetId));
                account.setEnrolledSegments(getEnrolledSegments(targetId));
                account.setUnenrolledSegments(getUnenrolledSegments(targetId));

                log.info("Account found: {}", account);
                return account;
            } else {
                log.warn("Account not found with targetId: {}", targetId);
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to query account from PostgreSQL", e);
            throw new RuntimeException("Failed to query PostgreSQL for account", e);
        }
    }

    /**
     * Get present segments for an account
     */
    private List<TestSegmentData> getPresentSegments(Integer targetId) {
        return getSegmentsByClassification(targetId, "present");
    }

    /**
     * Get enrolled segments for an account
     */
    private List<TestSegmentData> getEnrolledSegments(Integer targetId) {
        return getSegmentsByClassification(targetId, "enrolled");
    }

    /**
     * Get unenrolled segments for an account
     */
    private List<TestSegmentData> getUnenrolledSegments(Integer targetId) {
        return getSegmentsByClassification(targetId, "unenrolled");
    }

    /**
     * Get segments by classification
     */
    private List<TestSegmentData> getSegmentsByClassification(Integer targetId, String classification) {
        log.debug("Querying {} segments for targetId: {}", classification, targetId);

        String query = """
            SELECT s.segment_id, s.segment_name
            FROM test_schema.account_segments s
            WHERE s.targetid = ? AND s.classification = ?
            ORDER BY s.segment_id
            """;

        List<TestSegmentData> segments = new ArrayList<>();

        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            pstmt.setString(2, classification);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TestSegmentData segment = TestSegmentData.builder()
                        .segment(rs.getInt("segment_id"))
                        .segmentName(rs.getString("segment_name"))
                        .build();
                segments.add(segment);
            }

            log.debug("Found {} {} segments", segments.size(), classification);
        } catch (Exception e) {
            log.error("Failed to query segments from PostgreSQL", e);
            throw new RuntimeException("Failed to query PostgreSQL for segments", e);
        }

        return segments;
    }

    /**
     * Insert test account into PostgreSQL
     */
    public void insertAccount(TestAccountData account) {
        log.info("Inserting account into PostgreSQL: {}", account);

        String query = """
            INSERT INTO test_schema.accounts (targetid, targetname, ttpid, created_at, updated_at)
            VALUES (?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            ON CONFLICT (targetid) DO UPDATE
            SET ttpid = EXCLUDED.ttpid, updated_at = CURRENT_TIMESTAMP
            """;

        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, account.getTargetId());
            pstmt.setString(2, account.getTargetName());
            pstmt.setString(3, account.getTtpId());

            int rowsAffected = pstmt.executeUpdate();
            log.debug("Account insert/update completed. Rows affected: {}", rowsAffected);

            // Insert segments
            insertSegments(account);

        } catch (Exception e) {
            log.error("Failed to insert account into PostgreSQL", e);
            throw new RuntimeException("Failed to insert account into PostgreSQL", e);
        }
    }

    /**
     * Insert segments for an account
     */
    private void insertSegments(TestAccountData account) {
        log.debug("Inserting segments for account: {}", account.getTargetId());

        String query = """
            INSERT INTO test_schema.account_segments (targetid, segment_id, segment_name, classification, created_at)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            // Insert present segments
            for (TestSegmentData segment : account.getPresentSegments()) {
                insertSegmentRow(pstmt, account.getTargetId(), segment, "present");
            }

            // Insert enrolled segments
            for (TestSegmentData segment : account.getEnrolledSegments()) {
                insertSegmentRow(pstmt, account.getTargetId(), segment, "enrolled");
            }

            // Insert unenrolled segments
            for (TestSegmentData segment : account.getUnenrolledSegments()) {
                insertSegmentRow(pstmt, account.getTargetId(), segment, "unenrolled");
            }

            log.info("Segments inserted for account: {}", account.getTargetId());

        } catch (Exception e) {
            log.error("Failed to insert segments", e);
            throw new RuntimeException("Failed to insert segments", e);
        }
    }

    /**
     * Helper to insert single segment row
     */
    private void insertSegmentRow(PreparedStatement pstmt, Integer targetId,
                                  TestSegmentData segment, String classification) throws Exception {
        pstmt.setInt(1, targetId);
        pstmt.setInt(2, segment.getSegment());
        pstmt.setString(3, segment.getSegmentName());
        pstmt.setString(4, classification);
        pstmt.addBatch();
    }

    /**
     * Update account TTPID
     */
    public void updateAccountTtpId(Integer targetId, String ttpId) {
        log.info("Updating TTPID for targetId: {} to: {}", targetId, ttpId);

        String query = """
            UPDATE test_schema.accounts
            SET ttpid = ?, updated_at = CURRENT_TIMESTAMP
            WHERE targetid = ?
            """;

        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, ttpId);
            pstmt.setInt(2, targetId);

            int rowsAffected = pstmt.executeUpdate();
            log.debug("TTPID update completed. Rows affected: {}", rowsAffected);

        } catch (Exception e) {
            log.error("Failed to update TTPID in PostgreSQL", e);
            throw new RuntimeException("Failed to update TTPID", e);
        }
    }

    /**
     * Check if account exists
     */
    public boolean accountExists(Integer targetId) {
        log.debug("Checking if account exists: {}", targetId);

        String query = "SELECT 1 FROM test_schema.accounts WHERE targetid = ?";

        try (Connection conn = postgresDataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, targetId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (Exception e) {
            log.error("Failed to check if account exists", e);
            throw new RuntimeException("Failed to check account existence", e);
        }
    }

    /**
     * Delete account by targetId (cascades to segments)
     */
    public void deleteAccount(Integer targetId) {
        log.info("Deleting account from PostgreSQL: {}", targetId);

        String deleteSegmentsQuery = """
            DELETE FROM test_schema.account_segments WHERE targetid = ?
            """;

        String deleteAccountQuery = """
            DELETE FROM test_schema.accounts WHERE targetid = ?
            """;

        try (Connection conn = postgresDataSource.getConnection()) {
            conn.setAutoCommit(false);

            // Delete segments first
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSegmentsQuery)) {
                pstmt.setInt(1, targetId);
                int deletedSegments = pstmt.executeUpdate();
                log.debug("Deleted {} segments", deletedSegments);
            }

            // Then delete account
            try (PreparedStatement pstmt = conn.prepareStatement(deleteAccountQuery)) {
                pstmt.setInt(1, targetId);
                int deletedAccounts = pstmt.executeUpdate();
                log.debug("Deleted {} accounts", deletedAccounts);
            }

            conn.commit();
            log.info("Account deletion completed successfully");

        } catch (Exception e) {
            log.error("Failed to delete account from PostgreSQL", e);
            throw new RuntimeException("Failed to delete account", e);
        }
    }

    /**
     * Truncate all test data
     */
    public void truncateTestData() {
        log.warn("Truncating all test data from PostgreSQL");

        try (Connection conn = postgresDataSource.getConnection()) {
            conn.setAutoCommit(false);

            try (var stmt = conn.createStatement()) {
                stmt.execute("TRUNCATE TABLE test_schema.account_segments CASCADE");
                stmt.execute("TRUNCATE TABLE test_schema.accounts CASCADE");
                log.info("Test data truncated successfully");
            }

            conn.commit();

        } catch (Exception e) {
            log.error("Failed to truncate test data", e);
            throw new RuntimeException("Failed to truncate test data", e);
        }
    }

    /**
     * Get connection for custom queries
     */
    public Connection getConnection() throws Exception {
        return postgresDataSource.getConnection();
    }

    /**
     * Test database connection
     */
    public void testConnection() throws Exception {
        try (Connection conn = postgresDataSource.getConnection()) {
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery("SELECT 1");
            if (rs.next()) {
                log.info("PostgreSQL connection test: SUCCESS");
            }
        }
    }
}