package com.example.demo.validator;

import com.example.demo.model.offer.OfferState;
import com.example.demo.utils.LoggerUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OfferItemValidator extends CommonValidator {

    public void validatePresent(List<OfferState> offers, Integer offerId) {
        boolean present = offers.stream().anyMatch(o -> o.getOfferId().equals(offerId));
        validateCondition(present, "Offer " + offerId + " not found in the provided list.");
        LoggerUtil.info("Offer " + offerId + " found in list.");
    }

    public void validateNotPresent(List<OfferState> offers, Integer offerId) {
        boolean present = offers.stream().anyMatch(o -> o.getOfferId().equals(offerId));
        validateCondition(!present, "Offer " + offerId + " SHOULD NOT be present in the provided list.");
        LoggerUtil.info("Offer " + offerId + " verified as NOT present in list.");
    }

    public void validateStatus(List<OfferState> offers, Integer offerId, String expectedStatus) {
        OfferState offer = offers.stream()
                .filter(o -> o.getOfferId().equals(offerId))
                .findFirst()
                .orElse(null);

        validateCondition(offer != null, "Offer " + offerId + " not found to check status.");
        
        if (!expectedStatus.equalsIgnoreCase(offer.getStatus())) {
            validateCondition(false, "Offer " + offerId + " status mismatch. Expected: " + expectedStatus + ", Actual: " + offer.getStatus());
        }
        LoggerUtil.info("Offer " + offerId + " status verified as " + expectedStatus);
    }
}
