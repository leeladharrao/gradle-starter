package com.example.demo.stepdef;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.connectors.IPostgresConnector;
import com.example.demo.context.ScenarioContext;
import com.example.demo.model.event.AccountEvent;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.offer.OfferState;
import com.example.demo.model.segment.Segment;
import com.example.demo.utils.LoggerUtil;
import com.example.demo.utils.WaitUtil;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatabaseStepDef {

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private IPostgresConnector postgresConnector;

    @Autowired
    private IDatabase2Connector database2Connector;

    @When("the current enrolled offers for BA {int} are retrieved from DB2")
    public void retrieveCurrentEnrolledOffersFromDB2(Integer baId) throws Exception {
        LoggerUtil.testStep("Current enrolled offers for BA " + baId + " are retrieved from DB2");

        List<OfferState> currentOffers = database2Connector.queryEnrolledOffers(baId, baId);

        for (OfferState offer : currentOffers) {
            scenarioContext.addPreviousEnrolledOffer(offer);
        }

        LoggerUtil.info("Retrieved {} current enrolled offers from DB2", currentOffers.size());
        currentOffers.forEach(o -> LoggerUtil.info("  - Offer ID: {}, Name: {}", o.getOfferId(), o.getOfferName()));
    }

    @When("the application retrieves the segment-to-offer mappings from the Postgres table")
    public void retrieveSegmentToOfferMappings() throws Exception {
        LoggerUtil.testStep("Application retrieves segment-to-offer mappings from Postgres table");

        List<Integer> classifiedSegments = scenarioContext.getClassifiedSegments();
        List<OfferMapping> mappings =
                postgresConnector.queryOffersBySegmentIds(classifiedSegments);

        scenarioContext.setOfferMappings(mappings);

        LoggerUtil.info("Retrieved {} segment-to-offer mappings from Postgres", mappings.size());
        mappings.forEach(m -> LoggerUtil.info("  - Segment: {}, Offer: {} ({})",
                m.getSegmentId(), m.getOfferId(), m.getOfferName()));
    }

    @When("the application determines the new set of eligible offers based on the updated segment classifications")
    public void determineNewEligibleOffers() throws Exception {
        LoggerUtil.testStep("Application determines new set of eligible offers");
        // This will be handled in OfferStepDef with calculation engine
        LoggerUtil.info("Eligible offers will be determined by calculation engine");
    }

    @When("the application enrolls the calculated offers and updates them in DB2")
    public void enrollOffersInDB2() throws Exception {
        LoggerUtil.testStep("Application enrolls calculated offers and updates them in DB2");

        // Wait for DB2 to be updated
        Integer baId = scenarioContext.getBaId();
        WaitUtil.waitForCondition("offers to be updated in DB2", () -> {
            try {
                List<OfferState> offers = database2Connector.queryEnrolledOffers(baId, baId);
                return offers != null && !offers.isEmpty();
            } catch (Exception e) {
                LoggerUtil.warn("Error checking offers: " + e.getMessage());
                return false;
            }
        }, 30000, 1000);

        LoggerUtil.info("Offers have been updated in DB2");
    }

    @Then("the currently enrolled offers for BA {int} are retrieved from DB2")
    public void retrieveCurrentlyEnrolledOffers(Integer baId) throws Exception {
        LoggerUtil.testStep("Currently enrolled offers for BA " + baId + " are retrieved from DB2");

        List<OfferState> actualOffers = database2Connector.queryEnrolledOffers(baId, baId);
        scenarioContext.setActualOffers(actualOffers);

        LoggerUtil.info("Retrieved {} currently enrolled offers from DB2", actualOffers.size());
        actualOffers.forEach(o -> LoggerUtil.info("  - Offer ID: {}, Name: {}, Status: {}",
                o.getOfferId(), o.getOfferName(), o.getStatus()));
    }
}