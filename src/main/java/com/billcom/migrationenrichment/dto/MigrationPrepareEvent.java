package com.billcom.migrationenrichment.dto;

import lombok.Data;

import java.util.List;
@Data
public class MigrationPrepareEvent {
    private String orderId;

    private String shoppingCartId;

    private String createdBy;

    private String tmcodeInitDesc;

    private String tmcodeInit;

    private String tmcodeCible;

    private String tmcodeCibleDesc;

    private String msisdn;
    private String coId;
    private List<ServiceMigrationDTO> services;
}
