package com.example.demo.connectors.impl;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.exceptions.*;
import com.example.demo.model.offer.OfferState;
import com.example.demo.utils.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.List;

@Component
public class Database2Connector implements IDatabase2Connector {

    @Autowired
    @Qualifier("db2JdbcTemplate")
    private final JdbcTemplate jdbcTemplate;

    public Database2Connector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<OfferState> queryEnrolledOffers(Integer targetId, Integer customerId) throws Exception {
        try {
            String sql = "SELECT target_id, customer_id, offer_id, offer_name, status FROM offers WHERE target_id = ? AND customer_id = ? AND status = 'ENROLLED'";
            List<OfferState> offers = jdbcTemplate.query(sql,
                    new Object[]{targetId, customerId},
                    (rs, rowNum) -> {
                        OfferState offer = new OfferState();
                        offer.setTargetId(rs.getInt("target_id"));
                        offer.setCustomerId(rs.getInt("customer_id"));
                        offer.setOfferId(rs.getInt("offer_id"));
                        offer.setOfferName(rs.getString("offer_name"));
                        offer.setStatus(rs.getString("status"));
                        return offer;
                    });
            LoggerUtil.info("Retrieved {} enrolled offers from DB2 for targetId: {}, customerId: {}", offers.size(), targetId, customerId);
            return offers;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offers from DB2", e);
            throw new DB2QueryException("Failed to query enrolled offers", e);
        }
    }

    @Override
    public List<OfferState> queryOffersByIds(List<Integer> offerIds) throws Exception {
        try {
            String placeholders = String.join(",", offerIds.stream().map(id -> "?").toArray(String[]::new));
            String sql = "SELECT target_id, customer_id, offer_id, offer_name, status FROM offers WHERE offer_id IN (" + placeholders + ")";
            List<OfferState> offers = jdbcTemplate.query(sql,
                    offerIds.toArray(),
                    (rs, rowNum) -> {
                        OfferState offer = new OfferState();
                        offer.setTargetId(rs.getInt("target_id"));
                        offer.setCustomerId(rs.getInt("customer_id"));
                        offer.setOfferId(rs.getInt("offer_id"));
                        offer.setOfferName(rs.getString("offer_name"));
                        offer.setStatus(rs.getString("status"));
                        return offer;
                    });
            LoggerUtil.info("Retrieved {} offers by ids from DB2", offers.size());
            return offers;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offers by ids from DB2", e);
            throw new DB2QueryException("Failed to query offers by ids", e);
        }
    }
}