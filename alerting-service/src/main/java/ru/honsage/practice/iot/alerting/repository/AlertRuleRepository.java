package ru.honsage.practice.iot.alerting.repository;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import ru.honsage.practice.iot.alerting.model.AlertRule;

@Repository
public class AlertRuleRepository {

    private final DatabaseClient db;

    public AlertRuleRepository(DatabaseClient db) {
        this.db = db;
    }

    public Flux<AlertRule> findAll() {
        return db.sql("SELECT id, metric, operator, threshold, severity FROM alert_rule")
                .map((row, meta) -> new AlertRule(
                        row.get("id", Long.class),
                        row.get("metric", String.class),
                        row.get("operator", String.class),
                        row.get("threshold", Double.class),
                        row.get("severity", String.class)
                ))
                .all();
    }
}