package com.billcom.migrationenrichment.dto;

import lombok.Data;
import java.util.List;

@Data
public class CommunServiceDTO {

    private String description;

    private List<ServiceParamDTO> param;

    private Integer sncode;

    private Integer spcode;

    private String shdes;

    private String spcodeShdes;
}