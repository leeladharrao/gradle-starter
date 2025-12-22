package com.example.demo.stepdef;

import com.example.demo.utils.DataSetup;
import com.example.demo.utils.KafkaHelper;
import com.example.demo.utils.LoggerUtil;
import com.example.demo.utils.LoggerUtil;
import com.example.demo.utils.ValidationUtils;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class AccountStepDef {

    @Autowired
    private DataSetup dataSetup;

    @Autowired
    private KafkaHelper kafkaHelper;

    @Autowired
    private ValidationUtils validationUtils;

    @Autowired
    private com.example.demo.context.ScenarioContext scenarioContext;

    // --- Given Steps ---
    
    @Given("^BA with id (\\d+) has an existing offer (.*)$")
    public void baHasExistingOffer(Integer baId, String existingOfferIds) throws Exception {
        LoggerUtil.testStep("BA " + baId + " has existing offers " + existingOfferIds);
        dataSetup.setupBaAndSegments(baId, ""); 
        
        List<Integer> offerIds = parseOfferIds(existingOfferIds);
        for (Integer id : offerIds) {
            // Emulate setting existing offer in context
            com.example.demo.model.offer.OfferState offer = new com.example.demo.model.offer.OfferState();
            offer.setOfferId(id);
            offer.setStatus("ENROLLED"); 
            scenarioContext.addPreviousEnrolledOffer(offer);
        }
    }

    @Given("BA with id {int} is expected to be classified into segments {string}")
    public void baClassifiedIntoSegments(Integer baId, String segments) throws Exception {
        dataSetup.setupBaAndSegments(baId, segments);
    }
    
    // --- When Steps ---

    @When("additional segments {string} are classified")
    public void additionalSegmentsClassified(String segments) throws Exception {
        // Logic to update segments in context
        LoggerUtil.info("Additional segments classified: " + segments);
        // dataSetup.appendSegments(segments); // Assume this method exists or similar logic
    }

    @When("the application consumes and processes the segmentation event for BA {int} topic {string}")
    public void basicFlow(Integer baId, String topic) throws Exception {
        dataSetup.loadSegmentMappings();
        kafkaHelper.publishSegmentationEvent(baId, topic);
        Thread.sleep(2000); // Wait for processing
    }

    // --- Then Steps ---

    @Then("the existing offer should be unenrolled")
    public void verifyExistingOfferUnenrolled() {
         Integer baId = scenarioContext.getBaId();
         // Assuming we have one existing offer for simplicity or retrieving from context
         // Validate Unenrollment flow
         // Correctly extracting list of IDs from previous context
         List<Integer> existingIds = new java.util.ArrayList<>(scenarioContext.getPreviousEnrolledOfferIds());
         validationUtils.validateUnenrollment(baId, existingIds);
    }

    @Then("^the new offer (.*) should be enrolled$")
    public void verifyNewOfferEnrolled(String newOfferIds) {
        Integer baId = scenarioContext.getBaId();
        List<Integer> offerIdList = parseOfferIds(newOfferIds);
        
        // Validate Enrollment flow
        validationUtils.validateEnrollment(baId, offerIdList);
    }
    
    @Then("no new offer should be enrolled")
    public void verifyNoNewOffer() {
        // Logic to verify no new enrollment
        // Could reuse checking count or specific absence if ID known
    }

    @Then("^the existing offer (.*) should remain enrolled$")
    public void verifyExistingOfferRemainsEnrolled(String existingOfferIds) {
        Integer baId = scenarioContext.getBaId();
        List<Integer> offerIdList = parseOfferIds(existingOfferIds);
        validationUtils.validateEnrollment(baId, offerIdList);
    }

    @Then("^the invalid offer (.*) should not be enrolled$")
    public void verifyInvalidOfferNotEnrolled(String invalidOfferIds) {
        Integer baId = scenarioContext.getBaId();
        List<Integer> offerIdList = parseOfferIds(invalidOfferIds);
        validationUtils.validateNotEnrolled(baId, offerIdList);
    }
    
    private List<Integer> parseOfferIds(String offerIds) {
        if (offerIds == null || offerIds.trim().isEmpty()) {
            return Collections.emptyList();
        }
        // Remove quotes if present
        String cleaned = offerIds.replace("\"", "").replace("'", "");
        return java.util.Arrays.stream(cleaned.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(java.util.stream.Collectors.toList());
    }

    // Previous Steps from consolidated files
    
    @Given("BA with id {int} is enrolled into offers based on segment classifications {string}")
    public void setupScenario(Integer baId, String segments) {
         dataSetup.setupBaAndSegments(baId, segments);
    }
}
