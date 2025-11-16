package com.example.demo.connectors;

import com.example.demo.exceptions.DB2QueryException;
import com.example.demo.model.offer.OfferState;
import com.example.demo.utils.LoggerUtil;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.List;

@Component
public class Database2H2Connector implements IDatabase2Connector {
    private final JdbcTemplate jdbcTemplate;

    public Database2H2Connector(@Qualifier("db2JdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<OfferState> queryEnrolledOffers(Integer targetId, Integer customerId) throws Exception {
        try {
            String sql = "SELECT target_id, customer_id, offer_id, offer_name, status FROM offers WHERE target_id = ? AND customer_id = ? AND status = 'ENROLLED'";
            List<OfferState> offers = jdbcTemplate.query(sql,
                    new Object[]{targetId, customerId},
                    (rs, rowNum) -> new OfferState(
                            rs.getInt("target_id"),
                            rs.getInt("customer_id"),
                            rs.getInt("offer_id"),
                            rs.getString("offer_name"),
                            rs.getString("status")
                    ));
            LoggerUtil.info("[H2] Retrieved {} enrolled offers for targetId: {}, customerId: {}", offers.size(), targetId, customerId);
            return offers;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offers from H2", e);
            throw new DB2QueryException("Failed to query enrolled offers from H2", e);
        }
    }

    @Override
    public List<OfferState> queryOffersByIds(List<Integer> offerIds) throws Exception {
        try {
            String placeholders = String.join(",", offerIds.stream().map(id -> "?").toArray(String[]::new));
            String sql = "SELECT target_id, customer_id, offer_id, offer_name, status FROM offers WHERE offer_id IN (" + placeholders + ")";
            List<OfferState> offers = jdbcTemplate.query(sql,
                    offerIds.toArray(),
                    (rs, rowNum) -> new OfferState(
                            rs.getInt("target_id"),
                            rs.getInt("customer_id"),
                            rs.getInt("offer_id"),
                            rs.getString("offer_name"),
                            rs.getString("status")
                    ));
            LoggerUtil.info("[H2] Retrieved {} offers by ids", offers.size());
            return offers;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offers by ids from H2", e);
            throw new DB2QueryException("Failed to query offers by ids from H2", e);
        }
    }
}
