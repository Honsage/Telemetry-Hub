# Telemetry Hub

Микросервисная система сбора и обработки IoT-телеметрии.

## Архитектура

```
Client → Traefik → API Gateway
                        ├── /api/telemetry → Ingestion Service
                        ├── /api/alerts    → Alerting Service
                        └── /api/incidents → Incident Service

Ingestion Service ──Kafka──→ Alerting Service ──Kafka──→ Incident Service
```

Traefik выполняет роль внешнего reverse proxy. API Gateway – единая точка входа для клиентских запросов, маршрутизирует их по трём бизнес-сервисам. Каждый сервис имеет собственную базу данных PostgreSQL; прямой доступ к чужим таблицам отсутствует.

## Сервисы

**Ingestion Service** (WebFlux, R2DBC, Kafka) – принимает телеметрию через `POST /api/telemetry`, сохраняет записи, публикует событие `TelemetryRecorded` в Kafka. Предоставляет SSE-поток `GET /api/telemetry/{deviceId}/stream` для получения новых записей в реальном времени.

**Alerting Service** (WebFlux, R2DBC, Kafka) – потребляет `telemetry.recorded`, проверяет записи по правилам из собственной базы. При срабатывании правила создаёт алерт и публикует `AlertRaised` в Kafka. Предоставляет `GET /api/alerts/{id}` для получения деталей алерта.

**Incident Service** (MVC, JPA, Kafka) – потребляет `alerts.raised`, создаёт инциденты. При создании инцидента синхронно запрашивает детали алерта у Alerting Service через `RestClient`. Обеспечивает идемпотентность: повторное событие с тем же `alertId` не создаёт второй инцидент (уникальный индекс на `alert_id` и проверка перед вставкой).

## Сценарий обработки

1. Устройство отправляет телеметрию: `POST /api/telemetry`.
2. Ingestion Service сохраняет запись и публикует `TelemetryRecorded` в Kafka.
3. Alerting Service проверяет запись по правилам. При превышении порога создаёт алерт и публикует `AlertRaised`.
4. Incident Service получает событие, запрашивает детали алерта у Alerting Service, создаёт инцидент.
5. Клиент может подписаться на SSE-поток и получать новые записи по мере поступления.

## Обработка отказов

Синхронный вызов Incident → Alerting выполняется через `RestClient` с timeout и retry. Circuit Breaker (Resilience4j) размыкается при недоступности Alerting Service. Fallback: если Alerting Service недоступен, инцидент создаётся с данными из события (`severity: UNAVAILABLE`, `threshold` и `actualValue` – `null`). Система не зависает и не завершается необработанным исключением.

Kafka-consumer настроен с `auto-offset-reset: earliest`: после восстановления сервиса необработанные события дочитываются.

## Корреляция запросов

API Gateway генерирует `X-Request-ID` (если клиент не прислал) и пробрасывает его в downstream-сервисы. Каждый сервис логирует идентификатор вместе с методом и путём запроса. По одному `X-Request-ID` прослеживается прохождение запроса через Gateway и сервис.

## Запуск

```
docker compose up --build
```

Поднимаются три инстанса PostgreSQL, Kafka в KRaft-режиме, Traefik, API Gateway и три бизнес-сервиса. Параметры баз данных, порты Kafka и Traefik задаются в `.env`.