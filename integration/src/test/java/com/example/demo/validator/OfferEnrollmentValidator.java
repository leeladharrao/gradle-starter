package com.example.demo.validator;

import com.example.demo.utils.LoggerUtil;

import java.util.Set;

public class OfferEnrollmentValidator {

    public boolean validateEnrolledOffers(Set<Integer> calculatedEnrolled, Set<Integer> actualEnrolled) {
        LoggerUtil.testStep("Validating enrolled offers");
        LoggerUtil.info("Calculated enrolled: {}", calculatedEnrolled);
        LoggerUtil.info("Actual enrolled: {}", actualEnrolled);

        boolean match = calculatedEnrolled.equals(actualEnrolled);
        if (match) {
            LoggerUtil.info("Enrolled offers validation PASSED");
        } else {
            LoggerUtil.info("Enrolled offers validation FAILED");
            Set<Integer> missing = new java.util.HashSet<>(calculatedEnrolled);
            missing.removeAll(actualEnrolled);
            Set<Integer> extra = new java.util.HashSet<>(actualEnrolled);
            extra.removeAll(calculatedEnrolled);
            LoggerUtil.info("Missing from actual: {}", missing);
            LoggerUtil.info("Extra in actual: {}", extra);
        }
        return match;
    }

    public boolean validateUnenrolledOffers(Set<Integer> calculatedUnenrolled, Set<Integer> actualUnenrolled) {
        LoggerUtil.testStep("Validating unenrolled offers");
        LoggerUtil.info("Calculated unenrolled: {}", calculatedUnenrolled);
        LoggerUtil.info("Actual unenrolled: {}", actualUnenrolled);

        boolean match = calculatedUnenrolled.equals(actualUnenrolled);
        if (match) {
            LoggerUtil.info("Unenrolled offers validation PASSED");
        } else {
            LoggerUtil.info("Unenrolled offers validation FAILED");
        }
        return match;
    }

    public boolean validateOffersNotPresent(Set<Integer> offersToNotBeEnrolled, Set<Integer> actualEnrolled) {
        LoggerUtil.testStep("Validating offers are NOT enrolled");
        LoggerUtil.info("Offers to NOT be enrolled: {}", offersToNotBeEnrolled);
        LoggerUtil.info("Actual enrolled: {}", actualEnrolled);

        Set<Integer> intersection = new java.util.HashSet<>(offersToNotBeEnrolled);
        intersection.retainAll(actualEnrolled);

        boolean valid = intersection.isEmpty();
        if (valid) {
            LoggerUtil.info("Validation PASSED - no offers are enrolled");
        } else {
            LoggerUtil.info("Validation FAILED - following offers should not be enrolled: {}", intersection);
        }
        return valid;
    }

    public boolean validateOfferStateTransition(Set<Integer> previousOffers, Set<Integer> calculatedOffers, Set<Integer> actualOffers) {
        LoggerUtil.testStep("Validating offer state transition");
        LoggerUtil.info("Previous offers: {}", previousOffers);
        LoggerUtil.info("Calculated offers: {}", calculatedOffers);
        LoggerUtil.info("Actual offers: {}", actualOffers);

        // Calculate expected additions and removals
        Set<Integer> expectedToAdd = new java.util.HashSet<>(calculatedOffers);
        expectedToAdd.removeAll(previousOffers);

        Set<Integer> expectedToRemove = new java.util.HashSet<>(previousOffers);
        expectedToRemove.removeAll(calculatedOffers);

        LoggerUtil.info("Expected to add: {}", expectedToAdd);
        LoggerUtil.info("Expected to remove: {}", expectedToRemove);

        // Verify actual matches calculated
        boolean match = calculatedOffers.equals(actualOffers);

        if (match) {
            LoggerUtil.info("Offer state transition validation PASSED");
        } else {
            LoggerUtil.info("Offer state transition validation FAILED");
            Set<Integer> missing = new java.util.HashSet<>(calculatedOffers);
            missing.removeAll(actualOffers);
            Set<Integer> extra = new java.util.HashSet<>(actualOffers);
            extra.removeAll(calculatedOffers);
            LoggerUtil.info("Missing from actual: {}", missing);
            LoggerUtil.info("Extra in actual: {}", extra);
        }
        return match;
    }

    public boolean validateAllOffersFromSegmentsMapped(Set<Integer> classifiedSegments, Set<Integer> actualEnrolled, Set<Integer> allMappedOffers) {
        LoggerUtil.testStep("Validating all offers from classified segments are enrolled");
        LoggerUtil.info("Classified segments: {}", classifiedSegments);
        LoggerUtil.info("Actual enrolled offers: {}", actualEnrolled);
        LoggerUtil.info("All mapped offers for segments: {}", allMappedOffers);

        boolean valid = actualEnrolled.containsAll(allMappedOffers);
        if (valid) {
            LoggerUtil.info("Validation PASSED - all mapped offers are enrolled");
        } else {
            Set<Integer> missing = new java.util.HashSet<>(allMappedOffers);
            missing.removeAll(actualEnrolled);
            LoggerUtil.info("Validation FAILED - missing enrolled offers: {}", missing);
        }
        return valid;
    }
}