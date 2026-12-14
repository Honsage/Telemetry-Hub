package ru.honsage.practice.iot.ingestion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.honsage.practice.iot.ingestion.kafka.TelemetryProducer;
import ru.honsage.practice.iot.ingestion.model.TelemetryRecord;
import ru.honsage.practice.iot.ingestion.repository.TelemetryRepository;

import java.time.Duration;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private final TelemetryRepository repository;
    private final TelemetryProducer producer;

    public TelemetryController(TelemetryRepository repository, TelemetryProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    @GetMapping("/{deviceId}")
    public Flux<TelemetryRecord> recent(@PathVariable String deviceId,
                                        @RequestParam(defaultValue = "10") int limit) {
        return repository.findRecentByDevice(deviceId, limit);
    }

    @GetMapping(value = "/{deviceId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<TelemetryRecord> stream(@PathVariable String deviceId) {
        return Flux.interval(Duration.ofSeconds(2))
                .take(10)
                .flatMap(seq -> repository.findRecentByDevice(deviceId, 1))
                .distinct();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TelemetryRecord> ingest(@RequestBody TelemetryRecord incoming) {
        TelemetryRecord toSave = new TelemetryRecord(
                null,
                incoming.deviceId(),
                incoming.temperature(),
                incoming.humidity(),
                incoming.timestamp() != null ? incoming.timestamp() : LocalDateTime.now()
        );
        return repository.save(toSave)
                .doOnNext(producer::publish);
    }
}