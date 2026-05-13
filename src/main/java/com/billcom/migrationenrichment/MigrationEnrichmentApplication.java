package com.billcom.migrationenrichment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka

public class MigrationEnrichmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(MigrationEnrichmentApplication.class, args);
    }

}
