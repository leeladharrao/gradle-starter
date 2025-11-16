package com.example.demo.model.offer;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfferCalculationResult {
    private Set<Integer> enrolledOffers;
    private Set<Integer> unenrolledOffers;
    private Set<Integer> offersToAdd;
    private Set<Integer> offersToRemove;

    public OfferCalculationResult(Set<Integer> enrolledOffers, Set<Integer> unenrolledOffers) {
        this.enrolledOffers = enrolledOffers;
        this.unenrolledOffers = unenrolledOffers;
        this.offersToAdd = new java.util.HashSet<>();
        this.offersToRemove = new java.util.HashSet<>();
    }
}