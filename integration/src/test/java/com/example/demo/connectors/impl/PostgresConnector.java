package com.example.demo.connectors.impl;

import com.example.demo.connectors.IPostgresConnector;
import com.example.demo.exceptions.PostgresQueryException;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.segment.Segment;
import com.example.demo.utils.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.List;

@Component
public class PostgresConnector implements IPostgresConnector {

    @Autowired
    @Qualifier("postgresJdbcTemplate")
    private final JdbcTemplate jdbcTemplate;

    public PostgresConnector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Segment> queryCurrentSegments(Integer targetId, Integer customerId) throws Exception {
        try {
            String sql = "SELECT segment_id, segment_name FROM segments WHERE target_id = ? AND customer_id = ?";
            List<Segment> segments = jdbcTemplate.query(sql,
                    new Object[]{targetId, customerId},
                    (rs, rowNum) -> {
                        Segment segment = new Segment();
                        segment.setSegmentId(rs.getInt("segment_id"));
                        segment.setSegmentName(rs.getString("segment_name"));
                        return segment;
                    });
            LoggerUtil.info("Retrieved {} segments for targetId: {}, customerId: {}", segments.size(), targetId, customerId);
            return segments;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query segments from Postgres", e);
            throw new PostgresQueryException("Failed to query segments", e);
        }
    }

    @Override
    public List<Segment> querySegmentsByIds(List<Integer> segmentIds) throws Exception {
        try {
            String placeholders = String.join(",", segmentIds.stream().map(id -> "?").toArray(String[]::new));
            String sql = "SELECT segment_id, segment_name FROM segments WHERE segment_id IN (" + placeholders + ")";
            List<Segment> segments = jdbcTemplate.query(sql,
                    segmentIds.toArray(),
                    (rs, rowNum) -> {
                        Segment segment = new Segment();
                        segment.setSegmentId(rs.getInt("segment_id"));
                        segment.setSegmentName(rs.getString("segment_name"));
                        return segment;
                    });
            LoggerUtil.info("Retrieved {} segments by ids", segments.size());
            return segments;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query segments by ids from Postgres", e);
            throw new PostgresQueryException("Failed to query segments by ids", e);
        }
    }

    @Override
    public List<OfferMapping> queryOffersBySegmentIds(List<Integer> segmentIds) throws Exception {
        try {
            String placeholders = String.join(",", segmentIds.stream().map(id -> "?").toArray(String[]::new));
            String sql = "SELECT segment_id, offer_id, offer_name FROM offer_segment_mapping WHERE segment_id IN (" + placeholders + ")";
            List<OfferMapping> mappings = jdbcTemplate.query(sql,
                    segmentIds.toArray(),
                    (rs, rowNum) -> {
                        OfferMapping mapping = new OfferMapping();
                        mapping.setSegmentId(rs.getInt("segment_id"));
                        mapping.setOfferId(rs.getInt("offer_id"));
                        mapping.setOfferName(rs.getString("offer_name"));
                        return mapping;
                    });
            LoggerUtil.info("Retrieved {} offer mappings for segments: {}", mappings.size(), segmentIds);
            return mappings;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offer mappings from Postgres", e);
            throw new PostgresQueryException("Failed to query offer mappings", e);
        }
    }
}