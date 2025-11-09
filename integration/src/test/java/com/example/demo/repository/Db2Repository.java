package com.example.demo.repository;

import com.example.demo.exception.RepositoryException;
import com.example.demo.model.TargetUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

/**
 * DB2 Repository
 * Data access layer for DB2 database operations
 * Uses Optional for null-safe returns and proper exception handling
 */
@Repository
public class Db2Repository {

    private static final Logger log = LoggerFactory.getLogger(Db2Repository.class);
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public Db2Repository(@Qualifier("db2DataSource") DataSource db2DataSource) {
        this.jdbcTemplate = new NamedParameterJdbcTemplate(db2DataSource);
    }

    /**
     * Find target user by ID
     * @return Optional containing TargetUser if found, empty otherwise
     */
    public Optional<TargetUser> findTargetUserById(String id) {
        String sql = """
                SELECT id, account_id, name, email, segment_id, segmentid
                FROM target_users 
                WHERE id = :id
            """;
        
        try {
            TargetUser user = jdbcTemplate.queryForObject(
                    sql,
                    new MapSqlParameterSource("id", id),
                    targetUserRowMapper()
            );
            log.debug("Found target user with ID: {}", id);
            return Optional.ofNullable(user);
        } catch (DataAccessException ex) {
            log.debug("Target user not found with ID: {}", id);
            return Optional.empty();
        }
    }

    /**
     * Find target user by account ID
     * @return Optional containing TargetUser if found, empty otherwise
     */
    public Optional<TargetUser> findTargetUserByAccountId(String accountId) {
        String sql = """
                SELECT id, account_id, name, email, segment_id, segmentid
                FROM target_users 
                WHERE account_id = :accountId
            """;
        
        try {
            TargetUser user = jdbcTemplate.queryForObject(
                    sql,
                    new MapSqlParameterSource("accountId", accountId),
                    targetUserRowMapper()
            );
            log.debug("Found target user with account ID: {}", accountId);
            return Optional.ofNullable(user);
        } catch (DataAccessException ex) {
            log.debug("Target user not found with account ID: {}", accountId);
            return Optional.empty();
        }
    }

    /**
     * Poll DB2 for data with retry logic (handles async processing)
     * @param id the user ID to poll for
     * @param maxAttempts maximum number of polling attempts
     * @param delayMs delay between attempts in milliseconds
     * @return Optional containing TargetUser if found within maxAttempts, empty otherwise
     */
    public Optional<TargetUser> pollTargetUserById(String id, int maxAttempts, long delayMs) 
            throws InterruptedException {
        log.debug("Polling for target user ID: {} (maxAttempts: {}, delayMs: {})", id, maxAttempts, delayMs);
        
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            Optional<TargetUser> result = findTargetUserById(id);
            if (result.isPresent()) {
                log.info("Found target user after {} attempt(s)", attempt);
                return result;
            }
            
            if (attempt < maxAttempts) {
                log.debug("Attempt {} failed, waiting {}ms before retry", attempt, delayMs);
                Thread.sleep(delayMs);
            }
        }
        
        log.warn("Target user not found after {} attempts", maxAttempts);
        return Optional.empty();
    }

    /**
     * Delete test data by ID
     * @throws RepositoryException if deletion fails
     */
    public void deleteTestData(String id) {
        String sql = "DELETE FROM target_users WHERE id = :id";
        
        try {
            int rowsAffected = jdbcTemplate.update(sql, new MapSqlParameterSource("id", id));
            log.info("Deleted {} row(s) for test ID: {}", rowsAffected, id);
        } catch (DataAccessException ex) {
            log.error("Failed to delete test data for ID: {}", id, ex);
            throw new RepositoryException("Failed to delete test data: " + id, ex);
        }
    }

    // Row Mapper
    private RowMapper<TargetUser> targetUserRowMapper() {
        return (rs, rowNum) -> {
            // Handle both segment_id and segmentid column names
            String segmentId = rs.getString("segment_id");
            if (segmentId == null) {
                segmentId = rs.getString("segmentid");
            }
            
            return new TargetUser(
                    rs.getString("id"),
                    rs.getString("account_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    segmentId
            );
        };
    }

    // Backward compatibility methods (deprecated)
    @Deprecated
    public java.util.Map<String, Object> queryTargetUsersById(String id) {
        return findTargetUserById(id)
                .map(TargetUser::toMap)
                .orElse(java.util.Collections.emptyMap());
    }

    @Deprecated
    public java.util.Map<String, Object> queryTargetUsersByAccountId(String accountId) {
        return findTargetUserByAccountId(accountId)
                .map(TargetUser::toMap)
                .orElse(java.util.Collections.emptyMap());
    }

    @Deprecated
    public java.util.Map<String, Object> pollTargetUsersById(String id, int maxAttempts, long delayMs) 
            throws InterruptedException {
        return pollTargetUserById(id, maxAttempts, delayMs)
                .map(TargetUser::toMap)
                .orElse(java.util.Collections.emptyMap());
    }

    @Deprecated
    public void cleanupTestData(String id) {
        deleteTestData(id);
    }
}
