package com.example.demo.model.offer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfferMapping {
    private Integer segmentId;
    private Integer offerId;
    private String offerName;
}
