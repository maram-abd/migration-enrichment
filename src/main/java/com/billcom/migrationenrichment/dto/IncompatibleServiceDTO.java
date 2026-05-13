package com.billcom.migrationenrichment.dto;

import lombok.Data;

@Data
public class IncompatibleServiceDTO {

    private String description;

    private Integer sncode;

    private Integer spcode;

    private String shdes;

    private String spcodeShdes;
}