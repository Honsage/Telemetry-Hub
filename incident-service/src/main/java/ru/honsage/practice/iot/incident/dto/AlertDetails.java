package ru.honsage.practice.iot.incident.dto;

import java.time.LocalDateTime;

public record AlertDetails(
        Long id,
        Long ruleId,
        String deviceId,
        String metric,
        double actualValue,
        double threshold,
        String severity,
        LocalDateTime createdAt
) {}