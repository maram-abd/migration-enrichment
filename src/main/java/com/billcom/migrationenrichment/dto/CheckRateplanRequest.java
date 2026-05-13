package com.billcom.migrationenrichment.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CheckRateplanRequest {

    private Integer rpcode;

    private String des;

    private String value;

    private Long coId;
}