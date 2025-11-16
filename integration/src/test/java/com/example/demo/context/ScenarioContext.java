package com.example.demo.context;

import com.example.demo.model.event.SnapshotEvent;
import com.example.demo.model.offer.OfferCalculationResult;
import com.example.demo.model.offer.OfferMapping;
import com.example.demo.model.offer.OfferState;
import com.example.demo.model.segment.Segment;
import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@ScenarioScope
public class ScenarioContext {
    private SnapshotEvent snapshotEvent;
    private List<Segment> currentSegments;
    private List<OfferMapping> offerMappings;
    private OfferCalculationResult calculatedOffers;
    private List<OfferState> actualOffers;
    private List<OfferState> previousEnrolledOffers;
    private List<Integer> classifiedSegments;
    private Integer baId;

    public ScenarioContext() {
        this.currentSegments = new ArrayList<>();
        this.offerMappings = new ArrayList<>();
        this.actualOffers = new ArrayList<>();
        this.previousEnrolledOffers = new ArrayList<>();
        this.classifiedSegments = new ArrayList<>();
    }

    // SnapshotEvent
    public SnapshotEvent getSnapshotEvent() {
        return snapshotEvent;
    }

    public void setSnapshotEvent(SnapshotEvent snapshotEvent) {
        this.snapshotEvent = snapshotEvent;
    }

    // Current Segments
    public List<Segment> getCurrentSegments() {
        return currentSegments;
    }

    public void setCurrentSegments(List<Segment> currentSegments) {
        this.currentSegments = currentSegments;
    }

    public void addCurrentSegment(Segment segment) {
        this.currentSegments.add(segment);
    }

    // Offer Mappings
    public List<OfferMapping> getOfferMappings() {
        return offerMappings;
    }

    public void setOfferMappings(List<OfferMapping> offerMappings) {
        this.offerMappings = offerMappings;
    }

    public void addOfferMapping(OfferMapping mapping) {
        this.offerMappings.add(mapping);
    }

    public OfferMapping getOfferMappingBySegmentId(Integer segmentId) {
        return offerMappings.stream()
                .filter(m -> m.getSegmentId().equals(segmentId))
                .findFirst()
                .orElse(null);
    }

    // Calculated Offers
    public OfferCalculationResult getCalculatedOffers() {
        return calculatedOffers;
    }

    public void setCalculatedOffers(OfferCalculationResult calculatedOffers) {
        this.calculatedOffers = calculatedOffers;
    }

    public Set<Integer> getCalculatedEnrolledOffers() {
        return calculatedOffers != null ? calculatedOffers.getEnrolledOffers() : Set.of();
    }

    public Set<Integer> getCalculatedUnenrolledOffers() {
        return calculatedOffers != null ? calculatedOffers.getUnenrolledOffers() : Set.of();
    }

    // Actual Offers from DB2
    public List<OfferState> getActualOffers() {
        return actualOffers;
    }

    public void setActualOffers(List<OfferState> actualOffers) {
        this.actualOffers = actualOffers;
    }

    public void addActualOffer(OfferState offer) {
        this.actualOffers.add(offer);
    }

    public Set<Integer> getActualEnrolledOfferIds() {
        return actualOffers.stream()
                .map(OfferState::getOfferId)
                .collect(java.util.stream.Collectors.toSet());
    }

    // Previous Enrolled Offers
    public List<OfferState> getPreviousEnrolledOffers() {
        return previousEnrolledOffers;
    }

    public void setPreviousEnrolledOffers(List<OfferState> previousEnrolledOffers) {
        this.previousEnrolledOffers = previousEnrolledOffers;
    }

    public void addPreviousEnrolledOffer(OfferState offer) {
        this.previousEnrolledOffers.add(offer);
    }

    public Set<Integer> getPreviousEnrolledOfferIds() {
        return previousEnrolledOffers.stream()
                .map(OfferState::getOfferId)
                .collect(java.util.stream.Collectors.toSet());
    }

    // Classified Segments
    public List<Integer> getClassifiedSegments() {
        return classifiedSegments;
    }

    public void setClassifiedSegments(List<Integer> classifiedSegments) {
        this.classifiedSegments = classifiedSegments;
    }

    public void addClassifiedSegment(Integer segmentId) {
        this.classifiedSegments.add(segmentId);
    }

    // BA ID
    public Integer getBaId() {
        return baId;
    }

    public void setBaId(Integer baId) {
        this.baId = baId;
    }

    // Clear all context
    public void clear() {
        snapshotEvent = null;
        currentSegments.clear();
        offerMappings.clear();
        calculatedOffers = null;
        actualOffers.clear();
        previousEnrolledOffers.clear();
        classifiedSegments.clear();
        baId = null;
    }
}