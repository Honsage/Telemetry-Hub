package ru.honsage.practice.iot.alerting.dto;

import java.time.LocalDateTime;

public record AlertRaised(
        Long alertId,
        Long ruleId,
        String deviceId,
        String metric,
        double actualValue,
        double threshold,
        String severity,
        LocalDateTime createdAt
) {}