package ru.honsage.practice.iot.ingestion.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.honsage.practice.iot.ingestion.dto.TelemetryRecorded;
import ru.honsage.practice.iot.ingestion.model.TelemetryRecord;

@Component
public class TelemetryProducer {

    public static final String TOPIC = "telemetry.recorded";

    private final KafkaTemplate<String, TelemetryRecorded> kafkaTemplate;

    public TelemetryProducer(KafkaTemplate<String, TelemetryRecorded> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(TelemetryRecord r) {
        TelemetryRecorded event = new TelemetryRecorded(
                r.id(), r.deviceId(), r.temperature(), r.humidity(), r.timestamp());
        kafkaTemplate.send(TOPIC, r.deviceId(), event);
    }
}