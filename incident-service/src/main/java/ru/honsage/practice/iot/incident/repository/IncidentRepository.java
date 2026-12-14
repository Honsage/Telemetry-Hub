package ru.honsage.practice.iot.incident.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.honsage.practice.iot.incident.model.Incident;

import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Optional<Incident> findByAlertId(Long alertId);
}