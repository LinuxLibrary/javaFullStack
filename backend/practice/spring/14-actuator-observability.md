# 14 - Actuator, Observability & Production Readiness — Practice

Source: [14 - Actuator, Observability & Production Readiness](../../spring/notes/14-actuator-observability.md)

## Practice Exercises

1. **Basic — Expose health and metrics.** Add `spring-boot-starter-actuator` and set `management.endpoints.web.exposure.include=health,info,metrics,prometheus`. Request the endpoints.
Expected output: `/actuator/health` returns `{"status":"UP"}` and `/actuator/prometheus` returns metric text.

2. **Intermediate — Custom health indicator.** Implement a `HealthIndicator` that checks a downstream URL; simulate the URL being unreachable.
Expected: `/actuator/health` reports `DOWN` with a detail describing the failure.

3. **Challenge — Business metric + correlation.** Register a `Counter` `orders.created`, increment it per order, and add a filter that copies `X-Correlation-Id` into MDC. Create 3 orders.
Expected: `/actuator/metrics/orders.created` shows `3.0` and log lines carry the correlation id.
