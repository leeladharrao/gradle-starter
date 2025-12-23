package com.example.demo.utils;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.model.offer.OfferState;
import com.example.demo.validator.CommonValidator;
import com.example.demo.validator.EventStoreValidator;
import com.example.demo.validator.OfferItemValidator;
import com.example.demo.validator.OfferTargetValidator;
import com.example.demo.validator.OfferValueValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ValidationUtils extends CommonValidator {

    @Autowired
    private IDatabase2Connector database2Connector;

    @Autowired
    private OfferItemValidator offerItemValidator;

    @Autowired
    private OfferTargetValidator offerTargetValidator;

    @Autowired
    private OfferValueValidator offerValueValidator;

    @Autowired
    private EventStoreValidator eventStoreValidator;

    public void validateEnrollment(Integer baId, List<Integer> offerIds) {
        try {
            // 1. Fetch all ENROLLED offers for this BA
            List<OfferState> enrolledOffers = database2Connector.queryOffersByStatus(baId, "ENROLLED");

            // 2. Validate presence in bulk
            validatePresent(enrolledOffers, offerIds);

            // 3. Validate status and other tables for each offer
            for (OfferState offer : enrolledOffers) {
                if (offerIds.contains(offer.getOfferId())) {
                    offerItemValidator.validateStatus(offer, "ENROLLED");
                    offerValueValidator.validateOfferValues(offer, Collections.emptyMap());
                    offerTargetValidator.validateOfferTarget(offer, baId, true);
                }
            }
            eventStoreValidator.validateEventStore(baId, enrolledOffers, "NEW_ENROLLMENT");

            LoggerUtil.info("Enrollment validation successful for Offers " + offerIds + ", BA " + baId);
        } catch (Exception e) {
            LoggerUtil.error("Enrollment validation failed", e);
            throw new AssertionError("Enrollment validation failed", e);
        }
    }

    public void validateUnenrollment(Integer baId, List<Integer> offerIds) {
        try {
            // 1. Fetch all UNENROLLED offers for this BA
            List<OfferState> unenrolledOffers = database2Connector.queryOffersByStatus(baId, "UNENROLLED");

            // 2. Validate presence in bulk
            validatePresent(unenrolledOffers, offerIds);

            // 3. Validate logic for each offer
            for (OfferState offer : unenrolledOffers) {
                if (offerIds.contains(offer.getOfferId())) {
                    offerItemValidator.validateStatus(offer, "UNENROLLED");
                    offerTargetValidator.validateOfferTarget(offer, baId, false);
                }
            }
            
            LoggerUtil.info("Unenrollment validation successful for Offers " + offerIds + ", BA " + baId);
        } catch (Exception e) {
            LoggerUtil.error("Unenrollment validation failed", e);
            throw new AssertionError("Unenrollment validation failed", e);
        }
    }

    public void validateNotEnrolled(Integer baId, List<Integer> offerIds) {
        try {
            // 1. Fetch all ENROLLED offers to ensure the offers are NOT among them
            List<OfferState> enrolledOffers = database2Connector.queryOffersByStatus(baId, "ENROLLED");

            // 2. Validate absence in bulk
            validateNotPresent(enrolledOffers, offerIds);
            
            LoggerUtil.info("Negative validation successful: Offers " + offerIds + " are NOT enrolled for BA " + baId);
        } catch (Exception e) {
            LoggerUtil.error("Negative validation failed", e);
            throw new AssertionError("Negative validation failed", e);
        }
    }





    public void validatePresent(List<OfferState> actualOffers, List<Integer> expectedOfferIds) {
        List<Integer> actualIds = actualOffers.stream()
                .map(OfferState::getOfferId)
                .collect(Collectors.toList());
        
        // Check if all expected IDs are in actual IDs
        List<Integer> missing = expectedOfferIds.stream()
                .filter(id -> !actualIds.contains(id))
                .collect(Collectors.toList());

        validateCondition(missing.isEmpty(), "Offers not found in the provided list: " + missing);
        LoggerUtil.info("Offers " + expectedOfferIds + " found in list.");
    }

    public void validateNotPresent(List<OfferState> actualOffers, List<Integer> unexpectedOfferIds) {
        List<Integer> actualIds = actualOffers.stream()
                .map(OfferState::getOfferId)
                .collect(Collectors.toList());

        // Check if ANY unexpected IDs are in actual IDs
        List<Integer> found = unexpectedOfferIds.stream()
                .filter(actualIds::contains)
                .collect(Collectors.toList());

        validateCondition(found.isEmpty(), "Offers SHOULD NOT be present but where found: " + found);
        LoggerUtil.info("Offers " + unexpectedOfferIds + " verified as NOT present in list.");
    }


}
