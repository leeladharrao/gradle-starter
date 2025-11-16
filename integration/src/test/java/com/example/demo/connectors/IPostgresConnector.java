package com.example.demo.connectors;


import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.segment.Segment;
import java.util.List;

public interface IPostgresConnector {
    List<Segment> queryCurrentSegments(Integer targetId, Integer customerId) throws Exception;
    List<Segment> querySegmentsByIds(List<Integer> segmentIds) throws Exception;
    List<OfferMapping> queryOffersBySegmentIds(List<Integer> segmentIds) throws Exception;
}