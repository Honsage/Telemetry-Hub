package ru.honsage.practice.iot.alerting.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.honsage.practice.iot.alerting.dto.TelemetryRecorded;
import ru.honsage.practice.iot.alerting.kafka.AlertProducer;
import ru.honsage.practice.iot.alerting.model.Alert;
import ru.honsage.practice.iot.alerting.model.AlertRule;
import ru.honsage.practice.iot.alerting.repository.AlertRepository;
import ru.honsage.practice.iot.alerting.repository.AlertRuleRepository;

import java.time.LocalDateTime;

@Service
public class AlertingService {

    private final AlertRuleRepository ruleRepository;
    private final AlertRepository alertRepository;
    private final AlertProducer producer;

    public AlertingService(AlertRuleRepository ruleRepository, AlertRepository alertRepository, AlertProducer producer) {
        this.ruleRepository = ruleRepository;
        this.alertRepository = alertRepository;
        this.producer = producer;
    }

    public Mono<Alert> evaluate(TelemetryRecorded telemetry) {
        return ruleRepository.findAll()
                .filter(rule -> matches(rule, telemetry))
                .next()
                .flatMap(rule -> {
                    Alert alert = new Alert(
                            null,
                            rule.id(),
                            telemetry.deviceId(),
                            rule.metric(),
                            metricValue(rule.metric(), telemetry),
                            rule.threshold(),
                            rule.severity(),
                            LocalDateTime.now()
                    );
                    return alertRepository.save(alert)
                            .doOnNext(producer::publish);
                });
    }

    private boolean matches(AlertRule rule, TelemetryRecorded t) {
        double value = metricValue(rule.metric(), t);
        return switch (rule.operator()) {
            case ">" -> value > rule.threshold();
            case "<" -> value < rule.threshold();
            default -> false;
        };
    }

    private double metricValue(String metric, TelemetryRecorded t) {
        return switch (metric) {
            case "temperature" -> t.temperature();
            case "humidity" -> t.humidity();
            default -> 0.0;
        };
    }
}