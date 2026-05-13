package com.billcom.migrationenrichment.service;

import com.billcom.migrationenrichment.dto.*;
import com.billcom.migrationenrichment.producer.MigrationStartProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MigrationService {

    private static final Logger log =
            LoggerFactory.getLogger(MigrationService.class);

    private final RestTemplate restTemplate;
    private final MigrationStartProducer migrationStartProducer;
    private final OrderHistoryService orderHistoryService;

    @Value("${api.category.url}")
    private String categoryUrl;

    @Value("${api.check.rateplan.url}")
    private String checkRateplanUrl;

    @Value("${api.eligibility.url}")
    private String eligibilityUrl;

    @Value("${api.get.type.url}")
    private String getTypeUrl;

    @Value("${apipdc.username}")
    private String pdcUsername;

    @Value("${apipdc.password}")
    private String pdcPassword;

    @Value("${apc.username}")
    private String apcUsername;

    @Value("${apc.password}")
    private String apcPassword;

    public void process(MigrationPrepareEvent event) {

        try {

            log.info("START MIGRATION ENRICHMENT FOR ORDER : {}", event.getOrderId());

            HttpHeaders pdcHeaders = new HttpHeaders();
            pdcHeaders.setContentType(MediaType.APPLICATION_JSON);
            pdcHeaders.setBasicAuth(pdcUsername, pdcPassword);

            HttpHeaders apcHeaders = new HttpHeaders();
            apcHeaders.setContentType(MediaType.APPLICATION_JSON);
            apcHeaders.setBasicAuth(apcUsername, apcPassword);

            // =====================================================
            // 1. CATEGORY
            // =====================================================
            GetCategoryRequest categoryRequest = new GetCategoryRequest();
            categoryRequest.setRpCodeInit(Integer.parseInt(event.getTmcodeInit()));
            categoryRequest.setRpCodeTarget(Integer.parseInt(event.getTmcodeCible()));

            ResponseEntity<GetCategoryResponse> categoryResponse =
                    restTemplate.exchange(categoryUrl, HttpMethod.POST,
                            new HttpEntity<>(categoryRequest, pdcHeaders),
                            GetCategoryResponse.class);

            if (categoryResponse.getBody() == null) {
                throw new RuntimeException("CATEGORY API FAILED");
            }

            String category = categoryResponse.getBody().getCategory();

            // =====================================================
            // 2. TYPE
            // =====================================================
            GetTypeRequest typeRequest = new GetTypeRequest();
            typeRequest.setRpCode(Integer.parseInt(event.getTmcodeCible()));

            ResponseEntity<GetTypeResponse> typeResponse =
                    restTemplate.exchange(getTypeUrl, HttpMethod.POST,
                            new HttpEntity<>(typeRequest, apcHeaders),
                            GetTypeResponse.class);

            if (typeResponse.getBody() == null) {
                throw new RuntimeException("GET TYPE API FAILED");
            }

            String type = typeResponse.getBody().getType();

            // =====================================================
            // 3. CHECK RATEPLAN
            // =====================================================
            CheckRateplanRequest checkRequest = new CheckRateplanRequest();
            checkRequest.setRpcode(Integer.parseInt(event.getTmcodeCible()));
            checkRequest.setCoId(Long.parseLong(event.getCoId()));
            checkRequest.setDes(event.getTmcodeCibleDesc());

            // =====================================================
            // 4. ELIGIBILITY
            // =====================================================
            if (!"simple".equalsIgnoreCase(type)) {

                GetEligibilityRequest eligibilityRequest = new GetEligibilityRequest();
                eligibilityRequest.setCoId(Long.parseLong(event.getCoId()));

                ResponseEntity<GetEligibilityResponse> eligibilityResponse =
                        restTemplate.exchange(eligibilityUrl, HttpMethod.POST,
                                new HttpEntity<>(eligibilityRequest, pdcHeaders),
                                GetEligibilityResponse.class);

                if (eligibilityResponse.getBody() == null) {
                    throw new RuntimeException("ELIGIBILITY API FAILED");
                }

                String value = eligibilityResponse.getBody().getOffer().stream()
                        .filter(o -> o.getRpcode()
                                .equals(Integer.parseInt(event.getTmcodeCible())))
                        .map(OfferDTO::getValue)
                        .findFirst()
                        .orElse(null);

                checkRequest.setValue(value);
            }

            // =====================================================
            // 5. CHECK RATEPLAN CALL
            // =====================================================
            ResponseEntity<CheckRateplanResponse> checkResponse =
                    restTemplate.exchange(
                            checkRateplanUrl,
                            HttpMethod.POST,
                            new HttpEntity<>(checkRequest, pdcHeaders),
                            CheckRateplanResponse.class
                    );

            CheckRateplanResponse check = checkResponse.getBody();

            if (check == null || !Boolean.TRUE.equals(check.getSuccessful())) {

                orderHistoryService.save(
                        event.getOrderId(),
                        "FAILED",
                        "migration-enrichment-service",
                        "migration-prepare",
                        "CHECK RATEPLAN FAILED"
                );

                throw new RuntimeException("CHECK RATEPLAN FAILED");
            }

            // =====================================================
            // 6. SERVICE PROCESSING (UNCHANGED LOGIC)
            // =====================================================
            List<ServiceMigrationDTO> finalServices = new ArrayList<>();
            List<ServiceMigrationDTO> inputServices = event.getServices();

            boolean isIntra = "intra".equalsIgnoreCase(category);

            for (ServiceMigrationDTO inputService : inputServices) {

                String spcode = inputService.getSpCode();

                CommunServiceDTO commun = check.getCommunServices().stream()
                        .filter(s -> s.getSpcode().toString().equals(spcode))
                        .findFirst()
                        .orElse(null);

                MissingServiceDTO missing = check.getMissingServices().stream()
                        .filter(s -> s.getSpcode().toString().equals(spcode))
                        .findFirst()
                        .orElse(null);

                if (commun != null) {
                    if (!isIntra) {
                        finalServices.add(inputService);
                    }
                } else {
                    finalServices.add(inputService);
                }
            }

            // =====================================================
            // 7. PRODUCE EVENT
            // =====================================================
            MigrationStartEvent startEvent = new MigrationStartEvent();
            startEvent.setTmcodeInit(event.getTmcodeInit());
            startEvent.setTmcodeCible(event.getTmcodeCible());
            startEvent.setMsisdn(event.getMsisdn());
            startEvent.setServices(finalServices);

            migrationStartProducer.send(startEvent);

            // =====================================================
            // SUCCESS TRACE
            // =====================================================
            orderHistoryService.save(
                    event.getOrderId(),
                    "SUCCESS",
                    "migration-enrichment-service",
                    "migration-prepare",
                    "Migration enrichment SUCCESS"
            );

            log.info("MIGRATION START EVENT SENT SUCCESSFULLY");

        } catch (Exception e) {

            log.error("ERROR IN MIGRATION SERVICE", e);

            orderHistoryService.save(
                    event.getOrderId(),
                    "FAILED",
                    "migration-enrichment-service",
                    "migration-prepare",
                    e.getMessage()
            );

            throw new RuntimeException(e);
        }
    }
}