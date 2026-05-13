package com.billcom.migrationenrichment.service;

import com.billcom.migrationenrichment.entities.OrderHistory;
import com.billcom.migrationenrichment.repository.OrderHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderHistoryService {

    private final OrderHistoryRepository repository;

    public void save(String orderId,
                     String status,
                     String microservice,
                     String topic,
                     String message) {

        OrderHistory hist = new OrderHistory();
        hist.setOrderId(orderId);
        hist.setStatus(status);
        hist.setMicroservice(microservice);
        hist.setTopic(topic);
        hist.setExecutionDate(LocalDateTime.now());
        hist.setMessage(message);

        repository.save(hist);
    }
}