package ru.honsage.practice.iot.alerting.controller;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.honsage.practice.iot.alerting.model.Alert;
import ru.honsage.practice.iot.alerting.repository.AlertRepository;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertRepository alertRepository;

    public AlertController(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @GetMapping("/{id}")
    public Mono<Alert> getById(@PathVariable Long id) {
        return alertRepository.findById(id);
    }

    @GetMapping
    public Flux<Alert> all() {
        return alertRepository.findAll();
    }
}