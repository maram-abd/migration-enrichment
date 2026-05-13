package com.billcom.migrationenrichment.dto;

import lombok.Data;
import java.util.List;

@Data
public class MigrationStartEvent {

    // Identifiants migration
    private String orderId;

    private String shoppingCartId;

    private String msisdn;

    // Offres
    private String tmcodeInit;

    private String tmcodeInitDesc;

    private String tmcodeCible;

    private String tmcodeCibleDesc;

    private List<ServiceMigrationDTO> services;
}