package ru.honsage.practice.iot.incident.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.honsage.practice.iot.incident.client.AlertingClient;
import ru.honsage.practice.iot.incident.dto.AlertDetails;
import ru.honsage.practice.iot.incident.dto.AlertRaised;
import ru.honsage.practice.iot.incident.model.Incident;
import ru.honsage.practice.iot.incident.repository.IncidentRepository;

import java.time.LocalDateTime;

@Service
public class IncidentService {

    private final IncidentRepository repository;
    private final AlertingClient alertingClient;

    public IncidentService(IncidentRepository repository, AlertingClient alertingClient) {
        this.repository = repository;
        this.alertingClient = alertingClient;
    }

    @Transactional
    public Incident createFromAlert(AlertRaised alert) {
        return repository.findByAlertId(alert.alertId())
                .orElseGet(() -> {
                    Double threshold = null;
                    Double actualValue = null;
                    String severity = "UNAVAILABLE";
                    try {
                        AlertDetails details = alertingClient.getAlert(alert.alertId());
                        if (details != null) {
                            threshold = details.threshold();
                            actualValue = details.actualValue();
                            severity = details.severity();
                        }
                    } catch (Exception e) {
                        // Alerting недоступен — создаём с тем, что есть из события
                    }
                    Incident incident = new Incident(
                            alert.alertId(),
                            alert.deviceId(),
                            alert.metric(),
                            alert.delta(),
                            threshold,
                            actualValue,
                            severity,
                            "OPEN",
                            LocalDateTime.now()
                    );
                    return repository.save(incident);
                });
    }
}