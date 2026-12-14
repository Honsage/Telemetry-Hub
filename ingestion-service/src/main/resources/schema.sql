CREATE TABLE IF NOT EXISTS telemetry (
    id          BIGSERIAL PRIMARY KEY,
    device_id   VARCHAR(64)  NOT NULL,
    temperature DOUBLE PRECISION NOT NULL,
    humidity    DOUBLE PRECISION NOT NULL,
    ts          TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_telemetry_device_ts
ON telemetry (device_id, ts DESC);