package ru.honsage.practice.iot.alerting.model;

import java.time.LocalDateTime;

public record Alert(
        Long id,
        Long ruleId,
        String deviceId,
        String metric,
        double actualValue,
        double threshold,
        String severity,
        LocalDateTime createdAt
) {}