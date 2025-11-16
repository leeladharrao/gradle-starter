package com.example.demo.engine;

import com.example.demo.model.offer.OfferCalculationResult;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.segment.Segment;
import com.example.demo.utils.LoggerUtil;
import org.apache.avro.generic.GenericRecord;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AccountOfferCalculationEngine extends OfferCalculationEngine {

    public AccountOfferCalculationEngine(List<OfferMapping> offerMappings, List<Segment> currentSegments, Set<Integer> previousEnrolledOffers) {
        super(offerMappings, currentSegments, previousEnrolledOffers);
    }

    @Override
    public OfferCalculationResult calculate(List<Integer> classifiedSegments) {
        LoggerUtil.testStep("Calculating expected offers for Account");

        Set<Integer> enrolledOffers = new HashSet<>();
        Set<Integer> unenrolledOffers = new HashSet<>();

        LoggerUtil.info("Classified segments: {}", classifiedSegments);

        // Map classified segments to offers using Postgres mappings
        for (OfferMapping mapping : offerMappings) {
            if (classifiedSegments.contains(mapping.getSegmentId())) {
                enrolledOffers.add(mapping.getOfferId());
                LoggerUtil.info("Added offer {} to enrolled set (from segment {})",
                        mapping.getOfferId(), mapping.getSegmentId());
            }
        }

        // Offers that were previously enrolled but not in new classifications
        unenrolledOffers = new HashSet<>(previousEnrolledOffers);
        unenrolledOffers.removeAll(enrolledOffers);

        LoggerUtil.info("Calculated enrolled offers: {}", enrolledOffers);
        LoggerUtil.info("Calculated unenrolled offers: {}", unenrolledOffers);

        Set<Integer> offersToAdd = new HashSet<>(enrolledOffers);
        offersToAdd.removeAll(previousEnrolledOffers);

        Set<Integer> offersToRemove = new HashSet<>(previousEnrolledOffers);
        offersToRemove.removeAll(enrolledOffers);

        LoggerUtil.info("Offers to add: {}", offersToAdd);
        LoggerUtil.info("Offers to remove: {}", offersToRemove);

        OfferCalculationResult result = new OfferCalculationResult(enrolledOffers, unenrolledOffers);
        result.setOffersToAdd(offersToAdd);
        result.setOffersToRemove(offersToRemove);

        return result;
    }
}
