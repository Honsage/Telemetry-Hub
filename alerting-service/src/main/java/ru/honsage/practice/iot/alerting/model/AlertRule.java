package ru.honsage.practice.iot.alerting.model;

public record AlertRule(
        Long id,
        String metric, // "temperature" | "humidity"
        String operator, // ">" | "<"
        double threshold,
        String severity // "WARNING" | "CRITICAL"
) {}