package ru.honsage.practice.iot.ingestion.repository;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.honsage.practice.iot.ingestion.model.TelemetryRecord;

import java.time.LocalDateTime;

@Repository
public class TelemetryRepository {

    private final DatabaseClient db;

    public TelemetryRepository(DatabaseClient db) {
        this.db = db;
    }

    public Mono<TelemetryRecord> save(TelemetryRecord r) {
        return db.sql("""
                        INSERT INTO telemetry (device_id, temperature, humidity, ts)
                        VALUES (:deviceId, :temperature, :humidity, :ts)
                        RETURNING id, device_id, temperature, humidity, ts
                        """)
                .bind("deviceId", r.deviceId())
                .bind("temperature", r.temperature())
                .bind("humidity", r.humidity())
                .bind("ts", r.timestamp())
                .map((row, meta) -> new TelemetryRecord(
                        row.get("id", Long.class),
                        row.get("device_id", String.class),
                        row.get("temperature", Double.class),
                        row.get("humidity", Double.class),
                        row.get("ts", LocalDateTime.class)
                ))
                .one();
    }

    public Flux<TelemetryRecord> findRecentByDevice(String deviceId, int limit) {
        return db.sql("""
                        SELECT id, device_id, temperature, humidity, ts
                        FROM telemetry
                        WHERE device_id = :deviceId
                        ORDER BY ts DESC
                        LIMIT :limit
                        """)
                .bind("deviceId", deviceId)
                .bind("limit", limit)
                .map((row, meta) -> new TelemetryRecord(
                        row.get("id", Long.class),
                        row.get("device_id", String.class),
                        row.get("temperature", Double.class),
                        row.get("humidity", Double.class),
                        row.get("ts", LocalDateTime.class)
                ))
                .all();
    }
}