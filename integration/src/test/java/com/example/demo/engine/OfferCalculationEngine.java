package com.example.demo.engine;

import com.example.demo.model.offer.OfferCalculationResult;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.segment.Segment;
import org.apache.avro.generic.GenericRecord;

import java.util.List;
import java.util.Set;

public abstract class OfferCalculationEngine {
    protected List<OfferMapping> offerMappings;
    protected List<Segment> currentSegments;
    protected Set<Integer> previousEnrolledOffers;

    public OfferCalculationEngine(List<OfferMapping> offerMappings, List<Segment> currentSegments, Set<Integer> previousEnrolledOffers) {
        this.offerMappings = offerMappings;
        this.currentSegments = currentSegments;
        this.previousEnrolledOffers = previousEnrolledOffers;
    }

    public abstract OfferCalculationResult calculate(List<Integer> classifiedSegments);

    protected Set<Integer> extractSegmentIds(Object segmentsList) {
        Set<Integer> segmentIds = new java.util.HashSet<>();
        if (segmentsList instanceof List) {
            List<?> list = (List<?>) segmentsList;
            for (Object item : list) {
                if (item instanceof GenericRecord) {
                    GenericRecord record = (GenericRecord) item;
                    Object segmentId = record.get("segment");
                    if (segmentId instanceof Integer) {
                        segmentIds.add((Integer) segmentId);
                    }
                }
            }
        }
        return segmentIds;
    }

    protected Set<Integer> calculateDelta(Set<Integer> newEnrolledOffers) {
        Set<Integer> offersToAdd = new java.util.HashSet<>(newEnrolledOffers);
        offersToAdd.removeAll(previousEnrolledOffers);

        Set<Integer> offersToRemove = new java.util.HashSet<>(previousEnrolledOffers);
        offersToRemove.removeAll(newEnrolledOffers);

        return offersToAdd;
    }
}