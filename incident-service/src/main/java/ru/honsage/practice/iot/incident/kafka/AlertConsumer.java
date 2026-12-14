package ru.honsage.practice.iot.incident.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.honsage.practice.iot.incident.dto.AlertRaised;
import ru.honsage.practice.iot.incident.service.IncidentService;

@Component
public class AlertConsumer {

    private final IncidentService incidentService;

    public AlertConsumer(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @KafkaListener(topics = "alerts.raised", groupId = "incident-service")
    public void onAlert(AlertRaised alert) {
        incidentService.createFromAlert(alert);
    }
}