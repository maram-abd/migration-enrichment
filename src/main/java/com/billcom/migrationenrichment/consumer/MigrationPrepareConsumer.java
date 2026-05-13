package com.billcom.migrationenrichment.consumer;

import com.billcom.migrationenrichment.dto.MigrationPrepareEvent;
import com.billcom.migrationenrichment.service.MigrationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MigrationPrepareConsumer {

    private static final Logger log = LoggerFactory.getLogger(MigrationPrepareConsumer.class);

    private final ObjectMapper objectMapper;
    private final MigrationService migrationService;

    @KafkaListener(topics = "${topic.migration-prepare}")
    public void consume(String message,Acknowledgment ack) {

        try {
            log.info("Migration message received: {}", message);

            MigrationPrepareEvent event =
                    objectMapper.readValue(message, MigrationPrepareEvent.class);

            migrationService.process(event);
            ack.acknowledge();


        } catch (Exception e) {
            log.error("Error processing migration message", e);
        }
    }
}