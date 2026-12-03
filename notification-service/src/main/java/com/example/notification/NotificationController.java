package com.example.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping("/register")
    public ResponseEntity<NotificationResponse> register(
            @RequestBody NotificationRequest request,
            @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId)
            throws InterruptedException {
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = java.util.UUID.randomUUID().toString();
        }
        MDC.put("correlationId", correlationId);
        try {
            log.info("notification request received student={} correlationId={}",
                    request.studentName(), correlationId);

            if ("FAIL".equalsIgnoreCase(request.studentName())) {
                log.warn("simulated notification failure correlationId={}", correlationId);
                return ResponseEntity.status(503).body(new NotificationResponse(
                        "FAILED", "Simulated notification outage", correlationId));
            }

            if ("DELAY".equalsIgnoreCase(request.studentName())) {
                Thread.sleep(3500);
            }

            log.info("notification sent student={} correlationId={}",
                    request.studentName(), correlationId);
            return ResponseEntity.ok(new NotificationResponse("SENT",
                    "Registration notification sent for " + request.studentName(), correlationId));
        } finally {
            MDC.clear();
        }
    }

    public record NotificationRequest(String studentName) {}
    public record NotificationResponse(String status, String message, String correlationId) {}
}
