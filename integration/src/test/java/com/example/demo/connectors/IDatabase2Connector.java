package com.example.demo.connectors;

import com.example.demo.model.offer.OfferState;

import java.util.List;

public interface IDatabase2Connector {
    List<com.example.demo.model.offer.OfferValue> queryOfferValues(Integer offerId) throws Exception;
    List<com.example.demo.model.offer.OfferTarget> queryOfferTargets(Integer offerId) throws Exception;
    List<OfferState> queryOffersByStatus(Integer baId, String status) throws Exception;
    List<String> queryEventStore(String eventId) throws Exception;
}
