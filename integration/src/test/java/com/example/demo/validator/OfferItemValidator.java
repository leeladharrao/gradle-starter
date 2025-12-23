package com.example.demo.validator;

import com.example.demo.model.offer.OfferState;
import com.example.demo.utils.LoggerUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OfferItemValidator extends CommonValidator {

    public void validateStatus(OfferState offer, String expectedStatus) {
        validateCondition(offer != null, "Offer object is null.");
        
        if (!expectedStatus.equalsIgnoreCase(offer.getStatus())) {
            validateCondition(false, "Offer " + offer.getOfferId() + " status mismatch. Expected: " + expectedStatus + ", Actual: " + offer.getStatus());
        }
        LoggerUtil.info("Offer " + offer.getOfferId() + " status verified as " + expectedStatus);
    }
}
