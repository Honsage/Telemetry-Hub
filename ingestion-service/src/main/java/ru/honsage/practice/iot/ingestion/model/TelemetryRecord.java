package ru.honsage.practice.iot.ingestion.model;

import java.time.LocalDateTime;

public record TelemetryRecord(
        Long id,
        String deviceId,
        double temperature,
        double humidity,
        LocalDateTime timestamp
) {}
