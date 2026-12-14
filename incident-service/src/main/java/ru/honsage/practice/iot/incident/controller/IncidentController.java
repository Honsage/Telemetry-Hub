package ru.honsage.practice.iot.incident.controller;

import org.springframework.web.bind.annotation.*;
import ru.honsage.practice.iot.incident.model.Incident;
import ru.honsage.practice.iot.incident.repository.IncidentRepository;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentRepository repository;

    public IncidentController(IncidentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Incident> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Incident getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow();
    }
}