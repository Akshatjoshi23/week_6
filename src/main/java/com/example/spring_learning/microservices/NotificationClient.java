package com.example.spring_learning.microservices;

import com.example.spring_learning.observability.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NotificationClient {
    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);
    private final RestClient restClient;
    private final MicroserviceProperties properties;

    public NotificationClient(RestClient restClient, MicroserviceProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public NotificationResponse sendRegistration(String studentName) {
        int attempts = properties.retries() + 1;
        RestClientException lastError = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                log.info("calling notification service attempt={}/{} correlationId={}",
                        attempt, attempts, MDC.get("correlationId"));
                return restClient.post()
                        .uri(properties.baseUrl() + "/api/notifications/register")
                        .header(CorrelationIdFilter.HEADER,
                                MDC.get("correlationId") == null
                                        ? java.util.UUID.randomUUID().toString()
                                        : MDC.get("correlationId"))
                        .body(new NotificationRequest(studentName))
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, (request, response) -> {
                            throw new RestClientException("Notification service returned "
                                    + response.getStatusCode().value());
                        })
                        .body(NotificationResponse.class);
            } catch (RestClientException exception) {
                lastError = exception;
                if (attempt < attempts) {
                    try {
                        Thread.sleep(200L * attempt);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new RestClientException("Notification retry interrupted", interrupted);
                    }
                }
            }
        }
        throw new RestClientException("Notification service unavailable after "
                + attempts + " attempts", lastError);
    }

    public record NotificationRequest(String studentName) {}
    public record NotificationResponse(String status, String message, String correlationId) {}
}
