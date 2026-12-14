package ru.honsage.practice.iot.ingestion.dto;

import java.time.LocalDateTime;

public record TelemetryRecorded(
        Long id,
        String deviceId,
        double temperature,
        double humidity,
        LocalDateTime timestamp
) {
}
