package com.example.demo.repository;

import com.example.demo.exception.DataNotFoundException;
import com.example.demo.exception.RepositoryException;
import com.example.demo.model.Account;
import com.example.demo.model.AccountSegmentMapping;
import com.example.demo.model.Segment;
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
 * PostgreSQL Repository
 * Data access layer for PostgreSQL database operations
 * Uses Optional for null-safe returns and proper exception handling
 */
@Repository
public class PostgreSQLRepository {

    private static final Logger log = LoggerFactory.getLogger(PostgreSQLRepository.class);
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PostgreSQLRepository(@Qualifier("postgresDataSource") DataSource postgresDataSource) {
        this.jdbcTemplate = new NamedParameterJdbcTemplate(postgresDataSource);
    }

    /**
     * Find account by account ID
     * @return Optional containing Account if found, empty otherwise
     */
    public Optional<Account> findAccountById(String accountId) {
        String sql = """
                SELECT account_id, account_name, email, segment_id 
                FROM accounts 
                WHERE account_id = :accountId
            """;
        
        try {
            Account account = jdbcTemplate.queryForObject(
                    sql,
                    new MapSqlParameterSource("accountId", accountId),
                    accountRowMapper()
            );
            log.debug("Found account with ID: {}", accountId);
            return Optional.ofNullable(account);
        } catch (DataAccessException ex) {
            log.debug("Account not found with ID: {}", accountId);
            return Optional.empty();
        }
    }

    /**
     * Find segment by segment ID
     * @return Optional containing Segment if found, empty otherwise
     */
    public Optional<Segment> findSegmentById(String segmentId) {
        String sql = """
                SELECT segment_id, segment_name, segment_code 
                FROM segments 
                WHERE segment_id = :segmentId
            """;
        
        try {
            Segment segment = jdbcTemplate.queryForObject(
                    sql,
                    new MapSqlParameterSource("segmentId", segmentId),
                    segmentRowMapper()
            );
            log.debug("Found segment with ID: {}", segmentId);
            return Optional.ofNullable(segment);
        } catch (DataAccessException ex) {
            log.debug("Segment not found with ID: {}", segmentId);
            return Optional.empty();
        }
    }

    /**
     * Find account with segment mapping
     * @return Optional containing AccountSegmentMapping if found, empty otherwise
     */
    public Optional<AccountSegmentMapping> findAccountWithSegmentMapping(String accountId) {
        String sql = """
                SELECT a.account_id, a.account_name, a.email, a.segment_id,
                       s.segment_name, s.segment_code
                FROM accounts a
                LEFT JOIN segments s ON a.segment_id = s.segment_id
                WHERE a.account_id = :accountId
            """;
        
        try {
            AccountSegmentMapping mapping = jdbcTemplate.queryForObject(
                    sql,
                    new MapSqlParameterSource("accountId", accountId),
                    accountSegmentMappingRowMapper()
            );
            log.debug("Found account with segment mapping for ID: {}", accountId);
            return Optional.ofNullable(mapping);
        } catch (DataAccessException ex) {
            log.debug("Account with segment mapping not found for ID: {}", accountId);
            return Optional.empty();
        }
    }

    /**
     * Find account or segment by ID (tries account first, then segment)
     * @throws DataNotFoundException if neither account nor segment is found
     */
    public Account findAccountOrSegmentById(String id) {
        Optional<Account> account = findAccountById(id);
        if (account.isPresent()) {
            return account.get();
        }
        
        Optional<Segment> segment = findSegmentById(id);
        if (segment.isPresent()) {
            // Convert segment to account-like structure for compatibility
            return new Account(
                    segment.get().segmentId(),
                    segment.get().segmentName(),
                    null,
                    segment.get().segmentId()
            );
        }
        
        throw new DataNotFoundException("No account or segment found with ID: " + id);
    }

    /**
     * Get mapping data for verification
     * @return Optional containing AccountSegmentMapping if found
     */
    public Optional<AccountSegmentMapping> findMappingData(String accountId) {
        return findAccountWithSegmentMapping(accountId);
    }

    // Row Mappers
    private RowMapper<Account> accountRowMapper() {
        return (rs, rowNum) -> new Account(
                rs.getString("account_id"),
                rs.getString("account_name"),
                rs.getString("email"),
                rs.getString("segment_id")
        );
    }

    private RowMapper<Segment> segmentRowMapper() {
        return (rs, rowNum) -> new Segment(
                rs.getString("segment_id"),
                rs.getString("segment_name"),
                rs.getString("segment_code")
        );
    }

    private RowMapper<AccountSegmentMapping> accountSegmentMappingRowMapper() {
        return (rs, rowNum) -> new AccountSegmentMapping(
                rs.getString("account_id"),
                rs.getString("account_name"),
                rs.getString("email"),
                rs.getString("segment_id"),
                rs.getString("segment_name"),
                rs.getString("segment_code")
        );
    }

    // Backward compatibility methods (deprecated - use Optional methods)
    @Deprecated
    public java.util.Map<String, Object> getAccountById(String accountId) {
        return findAccountById(accountId)
                .map(Account::toMap)
                .orElseThrow(() -> new DataNotFoundException("Account not found: " + accountId));
    }

    @Deprecated
    public java.util.Map<String, Object> getSegmentById(String segmentId) {
        return findSegmentById(segmentId)
                .map(Segment::toMap)
                .orElseThrow(() -> new DataNotFoundException("Segment not found: " + segmentId));
    }

    @Deprecated
    public java.util.Map<String, Object> getAccountOrSegmentId(String testId) {
        try {
            Account account = findAccountOrSegmentById(testId);
            return account.toMap();
        } catch (DataNotFoundException ex) {
            throw new RepositoryException(ex.getMessage(), ex);
        }
    }

    @Deprecated
    public java.util.Map<String, Object> getAccountWithSegmentMapping(String accountId) {
        return findAccountWithSegmentMapping(accountId)
                .map(AccountSegmentMapping::toMap)
                .orElseThrow(() -> new DataNotFoundException("Account mapping not found: " + accountId));
    }

    @Deprecated
    public java.util.Map<String, Object> getMappingData(String accountId) {
        return getAccountWithSegmentMapping(accountId);
    }
}
