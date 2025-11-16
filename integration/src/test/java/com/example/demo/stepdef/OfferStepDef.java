package com.example.demo.stepdef;

import com.example.demo.connectors.IPostgresConnector;
import com.example.demo.context.ScenarioContext;
import com.example.demo.engine.AccountOfferCalculationEngine;
import com.example.demo.model.offer.OfferCalculationResult;
import com.example.demo.utils.LoggerUtil;
import com.example.demo.validator.OfferEnrollmentValidator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.apache.avro.generic.GenericRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OfferStepDef {

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private IPostgresConnector postgresConnector;

    @Autowired
    private OfferEnrollmentValidator offerValidator;

    @When("the expected eligible offers are calculated based on the previous existing offers and the classified segments")
    public void calculateExpectedEligibleOffers() {
        LoggerUtil.testStep("Expected eligible offers are calculated based on previous existing offers and classified segments");

        Set<Integer> previousOffers = scenarioContext.getPreviousEnrolledOfferIds();
        AccountOfferCalculationEngine engine = new AccountOfferCalculationEngine(
                scenarioContext.getOfferMappings(),
                scenarioContext.getCurrentSegments(),
                previousOffers
        );

        OfferCalculationResult result = engine.calculate(scenarioContext.getClassifiedSegments());
        scenarioContext.setCalculatedOffers(result);

        LoggerUtil.info("Calculated enrolled offers: {}", result.getEnrolledOffers());
        LoggerUtil.info("Calculated unenrolled offers: {}", result.getUnenrolledOffers());
    }

    @Then("the actual enrolled offers recorded in DB2 match the expected eligible offers")
    public void validateActualMatchesExpected() {
        LoggerUtil.testStep("Actual enrolled offers match expected eligible offers");

        Set<Integer> calculatedEnrolled = scenarioContext.getCalculatedEnrolledOffers();
        Set<Integer> actualEnrolled = scenarioContext.getActualEnrolledOfferIds();

        boolean isValid = offerValidator.validateEnrolledOffers(calculatedEnrolled, actualEnrolled);

        if (!isValid) {
            throw new AssertionError("Actual offers in DB2 do not match expected calculated offers");
        }
    }

    @Then("all offers that correspond to segments in the Postgres mapping table must be enrolled in DB2")
    public void validateAllSegmentOffersEnrolled() {
        LoggerUtil.testStep("All offers corresponding to classified segments must be enrolled in DB2");

        // Get all offers mapped to classified segments
        Set<Integer> classifiedSegments = scenarioContext.getClassifiedSegments().stream()
                .collect(Collectors.toSet());

        Set<Integer> allMappedOffers = scenarioContext.getOfferMappings().stream()
                .filter(m -> classifiedSegments.contains(m.getSegmentId()))
                .map(com.example.demo.model.offer.OfferMapping::getOfferId)
                .collect(Collectors.toSet());

        Set<Integer> actualEnrolled = scenarioContext.getActualEnrolledOfferIds();

        boolean isValid = offerValidator.validateAllOffersFromSegmentsMapped(
                classifiedSegments,
                actualEnrolled,
                allMappedOffers
        );

        if (!isValid) {
            throw new AssertionError("Not all offers from classified segments are enrolled in DB2");
        }
    }
}