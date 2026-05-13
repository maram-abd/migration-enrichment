package com.billcom.migrationenrichment.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "order_history")
@Data
public class OrderHistory {

    @Id
    private String id;

    private String orderId;

    private String status;

    private String microservice;

    private String topic;

    private LocalDateTime executionDate;

    private String message;
}