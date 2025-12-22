package com.example.demo.connectors.impl;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.exceptions.*;
import com.example.demo.model.offer.OfferState;
import com.example.demo.model.offer.OfferTarget;
import com.example.demo.model.offer.OfferValue;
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
    public List<OfferValue> queryOfferValues(Integer offerId) throws Exception {
        try {
            String sql = "SELECT offer_id, val_key, val_value FROM OFFER_VALUES WHERE offer_id = ?";
            List<OfferValue> values = jdbcTemplate.query(sql,
                    new Object[]{offerId},
                    (rs, rowNum) -> {
                        OfferValue val = new OfferValue();
                        val.setOfferId(rs.getInt("offer_id"));
                        val.setKey(rs.getString("val_key"));
                        val.setValue(rs.getString("val_value"));
                        return val;
                    });
            LoggerUtil.info("Retrieved {} offer values from DB2 for offerId: {}", values.size(), offerId);
            return values;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offer values from DB2", e);
            throw new DB2QueryException("Failed to query offer values", e);
        }
    }

    @Override
    public List<OfferTarget> queryOfferTargets(Integer offerId) throws Exception {
        try {
            String sql = "SELECT offer_id, target_id, is_eligible FROM OFFER_TARGET WHERE offer_id = ?";
            List<OfferTarget> targets = jdbcTemplate.query(sql,
                    new Object[]{offerId},
                    (rs, rowNum) -> {
                        OfferTarget target = new OfferTarget();
                        target.setOfferId(rs.getInt("offer_id"));
                        target.setTargetId(rs.getInt("target_id"));
                        target.setIsEligible(rs.getBoolean("is_eligible"));
                        return target;
                    });
            LoggerUtil.info("Retrieved {} offer targets from DB2 for offerId: {}", targets.size(), offerId);
            return targets;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offer targets from DB2", e);
            throw new DB2QueryException("Failed to query offer targets", e);
        }
    }
    @Override
    public List<OfferState> queryOffersByStatus(Integer targetId, String status) throws Exception {
        try {
            String sql = "SELECT target_id, customer_id, offer_id, offer_name, status, start_date, end_date FROM OFFER_ITEM WHERE target_id = ? AND status = ?";
            List<OfferState> offers = jdbcTemplate.query(sql,
                    new Object[]{targetId, status},
                    (rs, rowNum) -> {
                        OfferState offer = new OfferState();
                        offer.setTargetId(rs.getInt("target_id"));
                        offer.setCustomerId(rs.getInt("customer_id"));
                        offer.setOfferId(rs.getInt("offer_id"));
                        offer.setOfferName(rs.getString("offer_name"));
                        offer.setStatus(rs.getString("status"));
                        offer.setStartDate(rs.getDate("start_date"));
                        offer.setEndDate(rs.getDate("end_date"));
                        return offer;
                    });
            LoggerUtil.info("Retrieved {} offers with status {} from DB2 for targetId: {}", offers.size(), status, targetId);
            return offers;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offers by status from DB2", e);
            throw new DB2QueryException("Failed to query offers by status", e);
        }
    }

    @Override
    public List<String> queryEventStore(String eventId) throws Exception {
        try {
            String sql = "SELECT payload FROM EVENT_STORE WHERE event_id = ?";
            List<String> payloads = jdbcTemplate.query(sql,
                    new Object[]{eventId},
                    (rs, rowNum) -> rs.getString("payload"));
            LoggerUtil.info("Retrieved {} events from EVENT_STORE for eventId: {}", payloads.size(), eventId);
            return payloads;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query EVENT_STORE", e);
            throw new DB2QueryException("Failed to query EVENT_STORE", e);
        }
    }
}