package com.example.demo.connectors;

import com.example.demo.exceptions.PostgresQueryException;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.segment.Segment;
import com.example.demo.utils.LoggerUtil;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.List;

@Component
public class PostgresH2Connector implements IPostgresConnector {
    private final JdbcTemplate jdbcTemplate;

    public PostgresH2Connector(@Qualifier("postgresJdbcTemplate") JdbcTemplate jdbcTemplate) {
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
            LoggerUtil.info("[H2] Retrieved {} segments for targetId: {}, customerId: {}", segments.size(), targetId, customerId);
            return segments;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query segments from H2", e);
            throw new PostgresQueryException("Failed to query segments from H2", e);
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
            LoggerUtil.info("[H2] Retrieved {} segments by ids", segments.size());
            return segments;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query segments by ids from H2", e);
            throw new PostgresQueryException("Failed to query segments by ids from H2", e);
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
                        mapping.getS(rs.getInt("offer_id"));
                        mapping.setOfferName(rs.getString("offer_name"));
                        return mapping;
                    });
            LoggerUtil.info("[H2] Retrieved {} offer mappings for segments: {}", mappings.size(), segmentIds);
            return mappings;
        } catch (Exception e) {
            LoggerUtil.error("Failed to query offer mappings from H2", e);
            throw new PostgresQueryException("Failed to query offer mappings from H2", e);
        }
    }
}