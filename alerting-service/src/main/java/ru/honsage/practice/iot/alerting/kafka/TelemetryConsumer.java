package ru.honsage.practice.iot.alerting.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.honsage.practice.iot.alerting.dto.TelemetryRecorded;
import ru.honsage.practice.iot.alerting.service.AlertingService;

@Component
public class TelemetryConsumer {

    private final AlertingService alertingService;

    public TelemetryConsumer(AlertingService alertingService) {
        this.alertingService = alertingService;
    }

    @KafkaListener(topics = "telemetry.recorded", groupId = "alerting-service")
    public void onTelemetry(TelemetryRecorded telemetry) {
        alertingService.evaluate(telemetry).subscribe();
    }
}