package ru.honsage.practice.iot.alerting.repository;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.honsage.practice.iot.alerting.model.Alert;

import java.time.LocalDateTime;

@Repository
public class AlertRepository {

    private final DatabaseClient db;

    public AlertRepository(DatabaseClient db) {
        this.db = db;
    }

    public Mono<Alert> save(Alert a) {
        return db.sql("""
                        INSERT INTO alert (rule_id, device_id, metric, actual_value, threshold, severity, created_at)
                        VALUES (:ruleId, :deviceId, :metric, :actualValue, :threshold, :severity, :createdAt)
                        RETURNING id, rule_id, device_id, metric, actual_value, threshold, severity, created_at
                        """)
                .bind("ruleId", a.ruleId())
                .bind("deviceId", a.deviceId())
                .bind("metric", a.metric())
                .bind("actualValue", a.actualValue())
                .bind("threshold", a.threshold())
                .bind("severity", a.severity())
                .bind("createdAt", a.createdAt())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    public Mono<Alert> findById(Long id) {
        return db.sql("""
                        SELECT id, rule_id, device_id, metric, actual_value, threshold, severity, created_at
                        FROM alert
                        WHERE id = :id
                        """)
                .bind("id", id)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    public Flux<Alert> findAll() {
        return db.sql("""
                        SELECT id, rule_id, device_id, metric, actual_value, threshold, severity, created_at
                        FROM alert
                        ORDER BY created_at DESC
                        """)
                .map((row, meta) -> mapRow(row))
                .all();
    }

    private Alert mapRow(io.r2dbc.spi.Row row) {
        return new Alert(
                row.get("id", Long.class),
                row.get("rule_id", Long.class),
                row.get("device_id", String.class),
                row.get("metric", String.class),
                row.get("actual_value", Double.class),
                row.get("threshold", Double.class),
                row.get("severity", String.class),
                row.get("created_at", LocalDateTime.class)
        );
    }
}