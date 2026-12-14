package ru.honsage.practice.iot.ingestion.stream;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import ru.honsage.practice.iot.ingestion.model.TelemetryRecord;

@Component
public class TelemetrySink {

    private final Sinks.Many<TelemetryRecord> sink =
            Sinks.many().multicast().onBackpressureBuffer();

    public void emit(TelemetryRecord record) {
        sink.tryEmitNext(record);
    }

    public Flux<TelemetryRecord> flux() {
        return sink.asFlux();
    }
}