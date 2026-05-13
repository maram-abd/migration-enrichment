package com.billcom.migrationenrichment.dto;

import lombok.Data;

import java.util.List;

@Data
public class ServiceMigrationDTO {


    private String snCode;


    private String spCode;


    private String description;


    private List<ServiceParamDTO> params;
}