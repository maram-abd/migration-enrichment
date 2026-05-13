package com.billcom.migrationenrichment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CheckRateplanResponse {

    @JsonProperty("isSuccessful")
    private Boolean successful;

    private String comment;

    private String bscsErrorCode;

    private List<CommunServiceDTO> communServices;

    private List<IncompatibleServiceDTO> incompatibleServices;

    private List<MissingServiceDTO> missingServices;
}