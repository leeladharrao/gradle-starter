package com.example.demo.utils;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.model.offer.OfferState;
import com.example.demo.validator.EventStoreValidator;
import com.example.demo.validator.OfferItemValidator;
import com.example.demo.validator.OfferTargetValidator;
import com.example.demo.validator.OfferValueValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ValidationUtils {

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

            for (Integer offerId : offerIds) {
                // 2. Validate presence and status in the fetched list
                offerItemValidator.validatePresent(enrolledOffers, offerId);
                offerItemValidator.validateStatus(enrolledOffers, offerId, "ENROLLED");

                // 3. Validate other tables
                offerValueValidator.validateOfferValues(offerId, Collections.emptyMap()); // Assuming empty/default
                offerTargetValidator.validateOfferTarget(offerId, baId, true);
            }
            // Event Store check is usually per BA (enrollment event), checking once per BA is verified logic?
            // "Event store for only enrollment". It implies checking the event happened.
            eventStoreValidator.validateEventStore(baId);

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

            for (Integer offerId : offerIds) {
                // 2. Validate presence and status in the fetched list
                offerItemValidator.validatePresent(unenrolledOffers, offerId);
                offerItemValidator.validateStatus(unenrolledOffers, offerId, "UNENROLLED");

                // 3. Validate Target (ineligible)
                offerTargetValidator.validateOfferTarget(offerId, baId, false);
            }
            
            LoggerUtil.info("Unenrollment validation successful for Offers " + offerIds + ", BA " + baId);
        } catch (Exception e) {
            LoggerUtil.error("Unenrollment validation failed", e);
            throw new AssertionError("Unenrollment validation failed", e);
        }
    }

    public void validateNotEnrolled(Integer baId, List<Integer> offerIds) {
        try {
            // 1. Fetch all ENROLLED offers to ensure the offer is NOT among them
            List<OfferState> enrolledOffers = database2Connector.queryOffersByStatus(baId, "ENROLLED");

            for (Integer offerId : offerIds) {
                // 2. Validate absence
                offerItemValidator.validateNotPresent(enrolledOffers, offerId);
            }
            
            LoggerUtil.info("Negative validation successful: Offers " + offerIds + " are NOT enrolled for BA " + baId);
        } catch (Exception e) {
            LoggerUtil.error("Negative validation failed", e);
            throw new AssertionError("Negative validation failed", e);
        }
    }
}
