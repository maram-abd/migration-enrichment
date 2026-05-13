package com.billcom.migrationenrichment.dto;

import lombok.Data;

import java.util.List;

@Data
public class GetEligibilityResponse {

    private String bscsErrorCode;

    private String comment;

    private boolean successful;

    private List<OfferDTO> offer;
}