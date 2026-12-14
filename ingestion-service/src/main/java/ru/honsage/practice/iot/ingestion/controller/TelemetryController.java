package ru.honsage.practice.iot.ingestion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.honsage.practice.iot.ingestion.kafka.TelemetryProducer;
import ru.honsage.practice.iot.ingestion.model.TelemetryRecord;
import ru.honsage.practice.iot.ingestion.repository.TelemetryRepository;
import ru.honsage.practice.iot.ingestion.stream.TelemetrySink;

import java.time.Duration;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private final TelemetryRepository repository;
    private final TelemetryProducer producer;
    private final TelemetrySink sink;

    public TelemetryController(TelemetryRepository repository, TelemetryProducer producer, TelemetrySink sink) {
        this.repository = repository;
        this.producer = producer;
        this.sink = sink;
    }

    @GetMapping("/{deviceId}")
    public Flux<TelemetryRecord> recent(@PathVariable String deviceId,
                                        @RequestParam(defaultValue = "10") int limit) {
        return repository.findRecentByDevice(deviceId, limit);
    }

    @GetMapping(value = "/{deviceId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<TelemetryRecord> stream(@PathVariable String deviceId) {
        return sink.flux()
                .filter(r -> deviceId.equals(r.deviceId()));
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
                .doOnNext(record -> {
                    producer.publish(record);
                    sink.emit(record);
                });
    }
}