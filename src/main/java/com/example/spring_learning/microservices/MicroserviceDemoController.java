package com.example.spring_learning.microservices;

import com.example.spring_learning.observability.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

@RestController
@RequestMapping("/api/microservice-demo")
public class MicroserviceDemoController {
    private final NotificationClient notificationClient;

    public MicroserviceDemoController(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    @PostMapping("/student-registration")
    public ResponseEntity<NotificationClient.NotificationResponse> registerStudent(
            @RequestParam(defaultValue = "Taylor Reed") String studentName) {
        try {
            return ResponseEntity.ok(notificationClient.sendRegistration(studentName));
        } catch (RestClientException exception) {
            String correlationId = MDC.get("correlationId");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .header(CorrelationIdFilter.HEADER, correlationId)
                    .body(new NotificationClient.NotificationResponse(
                            "DEGRADED", "Notification service unavailable after retries", correlationId));
        }
    }
}