package com.billcom.migrationenrichment.repository;

import com.billcom.migrationenrichment.entities.OrderHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderHistoryRepository
        extends MongoRepository<OrderHistory, String> {
}