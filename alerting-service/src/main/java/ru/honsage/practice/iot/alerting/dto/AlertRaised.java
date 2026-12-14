package ru.honsage.practice.iot.alerting.dto;

import java.time.LocalDateTime;

public record AlertRaised(
        Long alertId,
        String deviceId,
        String metric,
        double delta,
        LocalDateTime createdAt
) {}