package ru.honsage.practice.iot.incident.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "incident")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alert_id", nullable = false, unique = true)
    private Long alertId;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(name = "metric", nullable = false)
    private String metric;

    @Column(name = "delta", nullable = false)
    private double delta;

    @Column(name = "threshold")
    private Double threshold;

    @Column(name = "actual_value")
    private Double actualValue;

    @Column(name = "severity")
    private String severity;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Incident() {}

    public Incident(Long alertId, String deviceId, String metric, double delta,
                    Double threshold, Double actualValue, String severity,
                    String status, LocalDateTime createdAt) {
        this.alertId = alertId;
        this.deviceId = deviceId;
        this.metric = metric;
        this.delta = delta;
        this.threshold = threshold;
        this.actualValue = actualValue;
        this.severity = severity;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getAlertId() { return alertId; }
    public String getDeviceId() { return deviceId; }
    public String getMetric() { return metric; }
    public double getDelta() { return delta; }
    public Double getThreshold() { return threshold; }
    public Double getActualValue() { return actualValue; }
    public String getSeverity() { return severity; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(String status) { this.status = status; }
}