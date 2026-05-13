package com.billcom.migrationenrichment.producer;



import com.billcom.migrationenrichment.dto.MigrationStartEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MigrationStartProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @Value("${topic.migration-start}")
    private String topic;

    public void send(MigrationStartEvent event) {

        try {
            String json = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(topic, event.getTmcodeInit(), json);

        } catch (Exception e) {
            throw new RuntimeException("ERROR SENDING MIGRATION START EVENT", e);
        }
    }
}