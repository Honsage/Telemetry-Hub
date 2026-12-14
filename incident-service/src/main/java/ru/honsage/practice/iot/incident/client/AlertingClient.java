package ru.honsage.practice.iot.incident.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.honsage.practice.iot.incident.dto.AlertDetails;

@Component
public class AlertingClient {

    private final RestClient restClient;

    public AlertingClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://alerting-service:8080").build();
    }

    @Retry(name = "alerting")
    @CircuitBreaker(name = "alerting", fallbackMethod = "fallback")
    public AlertDetails getAlert(Long alertId) {
        return restClient.get()
                .uri("/api/alerts/{id}", alertId)
                .retrieve()
                .body(AlertDetails.class);
    }

    public AlertDetails fallback(Long alertId, Throwable t) {
        return null;
    }
}