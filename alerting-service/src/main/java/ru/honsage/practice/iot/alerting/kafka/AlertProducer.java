package ru.honsage.practice.iot.alerting.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.honsage.practice.iot.alerting.dto.AlertRaised;
import ru.honsage.practice.iot.alerting.model.Alert;

@Component
public class AlertProducer {

    public static final String TOPIC = "alerts.raised";

    private final KafkaTemplate<String, AlertRaised> kafkaTemplate;

    public AlertProducer(KafkaTemplate<String, AlertRaised> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Alert a) {
        double delta = a.actualValue() - a.threshold();
        AlertRaised event = new AlertRaised(
                a.id(), a.deviceId(), a.metric(), delta, a.createdAt());
        kafkaTemplate.send(TOPIC, a.deviceId(), event);
    }
}