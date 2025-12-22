package com.example.demo.utils;

import com.example.demo.connectors.IPostgresConnector;
import com.example.demo.context.ScenarioContext;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.offer.OfferState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DataSetup {

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private IPostgresConnector postgresConnector;

    public void setupBaAndSegments(Integer baId, String segmentsString) {
        List<Integer> segments = Arrays.stream(segmentsString.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        scenarioContext.setBaId(baId);
        scenarioContext.setClassifiedSegments(segments);
        
        LoggerUtil.info("Setup BA: " + baId + ", Segments: " + segments);
    }

    public void loadSegmentMappings() throws Exception {
        List<Integer> classifiedSegments = scenarioContext.getClassifiedSegments();
        List<OfferMapping> mappings = postgresConnector.queryOffersBySegmentIds(classifiedSegments);
        scenarioContext.setOfferMappings(mappings);
        LoggerUtil.info("Loaded " + mappings.size() + " segment mappings.");
    }
}
