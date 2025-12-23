package com.example.demo.validator;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.model.offer.OfferTarget;
import com.example.demo.utils.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OfferTargetValidator extends CommonValidator {

    @Autowired
    private IDatabase2Connector database2Connector;

    public void validateOfferTarget(com.example.demo.model.offer.OfferState offer, Integer targetId, Boolean expectedEligible) {
        try {
            Integer offerId = offer.getOfferId();
            List<OfferTarget> targets = database2Connector.queryOfferTargets(offerId);
            OfferTarget target = targets.stream()
                    .filter(t -> t.getTargetId().equals(targetId))
                    .findFirst()
                    .orElse(null);

            validateCondition(target != null, "Offer target not found for Offer " + offerId + ", Target " + targetId);

            if (expectedEligible != null) {
                validateCondition(expectedEligible.equals(target.getIsEligible()),
                        "Offer target eligibility mismatch. Expected: " + expectedEligible + ", Actual: " + target.getIsEligible());
            }
            LoggerUtil.info("Offer " + offerId + " target validated (Eligible: " + expectedEligible + ")");
        } catch (Exception e) {
            validateCondition(false, "Validation failed: " + e.getMessage());
        }
    }
}
