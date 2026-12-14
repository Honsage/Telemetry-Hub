package ru.honsage.practice.iot.incident.dto;

import java.time.LocalDateTime;

public record AlertRaised(
        Long alertId,
        String deviceId,
        String metric,
        double delta,
        LocalDateTime createdAt
) {}