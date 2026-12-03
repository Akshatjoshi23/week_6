package com.example.spring_learning.microservices;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "microservices.notification")
public record MicroserviceProperties(String baseUrl, int connectTimeoutMs,
                                     int readTimeoutMs, int retries) {
}
