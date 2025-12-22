package com.example.demo.model.offer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfferState {
    private Integer targetId;
    private Integer customerId;
    private Integer offerId;
    private String offerName;
    private String status;
    private java.sql.Date startDate;
    private java.sql.Date endDate;
}
