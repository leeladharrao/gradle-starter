package com.example.demo.connectors;

import com.example.demo.model.offer.OfferState;

import java.util.List;

public interface IDatabase2Connector {
    List<OfferState> queryEnrolledOffers(Integer targetId, Integer customerId) throws Exception;
    List<OfferState> queryOffersByIds(List<Integer> offerIds) throws Exception;
}
