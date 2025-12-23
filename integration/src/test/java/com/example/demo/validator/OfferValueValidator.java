package com.example.demo.validator;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.model.offer.OfferValue;
import com.example.demo.utils.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class OfferValueValidator extends CommonValidator {

    @Autowired
    private IDatabase2Connector database2Connector;

    public void validateOfferValues(com.example.demo.model.offer.OfferState offer, Map<String, String> expectedValues) {
        try {
            Integer offerId = offer.getOfferId();
            List<OfferValue> actualValues = database2Connector.queryOfferValues(offerId);
            Map<String, String> actualMap = actualValues.stream()
                    .collect(Collectors.toMap(OfferValue::getKey, OfferValue::getValue));

            for (Map.Entry<String, String> entry : expectedValues.entrySet()) {
                String key = entry.getKey();
                String expectedVal = entry.getValue();
                String actualVal = actualMap.get(key);

                validateCondition(actualVal != null && actualVal.equals(expectedVal), 
                        "Offer value mismatch for Offer " + offerId + ", Key " + key + ". Expected: " + expectedVal + ", Actual: " + actualVal);
            }
            LoggerUtil.info("Offer " + offerId + " values validated.");
        } catch (Exception e) {
            validateCondition(false, "Validation failed: " + e.getMessage());
        }
    }
}
