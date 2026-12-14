CREATE TABLE IF NOT EXISTS alert_rule (
    id        BIGSERIAL PRIMARY KEY,
    metric    VARCHAR(32) NOT NULL,
    operator  VARCHAR(4)  NOT NULL,
    threshold DOUBLE PRECISION NOT NULL,
    severity  VARCHAR(16) NOT NULL
);

CREATE TABLE IF NOT EXISTS alert (
    id           BIGSERIAL PRIMARY KEY,
    rule_id      BIGINT NOT NULL,
    device_id    VARCHAR(64) NOT NULL,
    metric       VARCHAR(32) NOT NULL,
    actual_value DOUBLE PRECISION NOT NULL,
    threshold    DOUBLE PRECISION NOT NULL,
    severity     VARCHAR(16) NOT NULL,
    created_at   TIMESTAMP NOT NULL
);

INSERT INTO alert_rule (metric, operator, threshold, severity)
SELECT 'temperature', '>', 80.0, 'CRITICAL'
WHERE NOT EXISTS (SELECT 1 FROM alert_rule WHERE metric = 'temperature' AND operator = '>');