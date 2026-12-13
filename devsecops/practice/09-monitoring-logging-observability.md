# 09 - Monitoring, Logging & Observability — Practice

Source: [09 - Monitoring, Logging & Observability](../notes/09-monitoring-logging-observability.md)

## Practice Exercises

1. **Basic — Expose Prometheus metrics in Spring Boot.** Add to `application.yml` and verify:
   ```yaml
   management:
     endpoints:
       web:
         exposure:
           include: health,prometheus
   ```
   Run: `curl -s http://localhost:8080/actuator/prometheus | head`
   Expected output: Prometheus text metrics like `# HELP jvm_memory_used_bytes ...`.

2. **Intermediate — Write a PromQL query for error rate.** In Prometheus/Grafana, run:
   ```promql
   sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
   /
   sum(rate(http_server_requests_seconds_count[5m]))
   ```
   Expected: a ratio (e.g. `0.01` = 1% errors); value spikes when 5xx responses increase.

3. **Challenge — Add a correlation ID and verify logs.** Configure log pattern (Logback) to include MDC:
   ```xml
   <pattern>%d{ISO8601} %-5level [%X{traceId}] %logger - %msg%n</pattern>
   ```
   Make a request that calls two services with the same `traceId`. Expected: both services' log lines contain the same `[traceId]` value, allowing end-to-end request tracing in Loki/ELK.
