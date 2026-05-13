package com.billcom.migrationenrichment.dto;

import lombok.Data;
import java.util.List;

@Data
public class MissingServiceDTO {

    private String description;

    private List<ParamDTO> param;

    private Integer sncode;

    private Integer spcode;

    private String shdes;

    private String spcodeShdes;
}