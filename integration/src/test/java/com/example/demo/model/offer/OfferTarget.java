package com.example.demo.model.offer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfferTarget {
    private Integer offerId;
    private Integer targetId;
    private Boolean isEligible;
}
