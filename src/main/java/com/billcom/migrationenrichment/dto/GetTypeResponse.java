package com.billcom.migrationenrichment.dto;

import lombok.Data;

@Data
public class GetTypeResponse {

    private String bscsErrorCode;

    private String comment;

    private boolean isSuccessful;

    private String type;
}