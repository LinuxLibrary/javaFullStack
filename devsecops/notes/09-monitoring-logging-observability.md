# 09 - Monitoring, Logging & Observability

## Overview
**Observability** is the ability to understand a system's internal state from
its outputs. It rests on three pillars — **metrics**, **logs**, and **traces** —
plus alerting. For Java/Spring and Kubernetes deployments, the common stack is
**Prometheus + Grafana**, **Loki/ELK** for logs, and **OpenTelemetry/Jaeger** for
traces. This note covers the concepts, tooling, and practical setup.

## Why it matters
- You can't fix what you can't see; alerts catch incidents before users do.
- Distributed systems fail in partial, non-obvious ways — traces localize them.
- Metrics guide capacity and performance decisions.

---

## The three pillars
```mermaid
flowchart TD
    Obs["Observability"] --> Metrics["Metrics<br/>numbers over time"]
    Obs --> Logs["Logs<br/>discrete events"]
    Obs --> Traces["Traces<br/>request across services"]
    Metrics --> Alert["Alerting & dashboards"]
    Logs --> Debug["Debugging & audit"]
    Traces --> Perf["Latency & dependency analysis"]
```
| Pillar | Answers | Tools |
|--------|---------|-------|
| **Metrics** | "Is it healthy? How fast?" | Prometheus, Grafana, Micrometer |
| **Logs** | "What happened at time T?" | ELK, Loki, Fluent Bit |
| **Traces** | "Where did this request slow down?" | OpenTelemetry, Jaeger, Zipkin |

---

## Metrics & Prometheus

### Metric types (Prometheus)
| Type | Use |
|------|-----|
| **Counter** | monotonic total (requests, errors) |
| **Gauge** | current value (memory, queue size) |
| **Histogram** | distribution/buckets (latency) |
| **Summary** | quantiles (client-side) |

### Spring Boot + Micrometer + Actuator
```xml
<dependency>
  <groupId>io.micrometer</groupId>
  <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  metrics:
    tags:
      application: ${spring.application.name}
```
Scrape endpoint: `GET /actuator/prometheus`

### Prometheus scrape config
```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'spring-boot'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['app:8080']
    scrape_interval: 15s
```
```mermaid
flowchart LR
    App["Spring Boot<br/>/actuator/prometheus"] -->|scrape 15s| Prom["Prometheus TSDB"]
    Prom -->|query| Graf["Grafana dashboards"]
    Prom -->|rules| Alert["Alertmanager → PagerDuty/Slack"]
```

### Common metrics to watch
- **RED**: Rate (requests/s), Errors, Duration (latency).
- **USE**: Utilization, Saturation, Errors (for resources).
- JVM: heap, GC pause time, threads.
- HTTP: requests/sec, p95/p99 latency, error rate.
- DB pool: active/idle connections, wait time.

### PromQL examples
```promql
# Request rate over 5 minutes
rate(http_server_requests_seconds_count[5m])

# p95 latency
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))

# Error ratio
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
  / sum(rate(http_server_requests_seconds_count[5m]))
```

---

## Logging

### Structured logging is best
Log JSON so machines can parse and filter:
```yaml
# Spring Boot (Logback JSON encoder)
logging:
  level:
    root: INFO
    com.example: DEBUG
```
```json
{"timestamp":"2026-01-01T10:00:00Z","level":"INFO",
 "logger":"OrderService","message":"Order placed","orderId":42}
```
- Include a **correlation/trace id** so logs across services join.
- Use levels deliberately: ERROR (actionable), WARN, INFO, DEBUG (off in prod).

### Log aggregation stacks
| Stack | Components |
|-------|-----------|
| **ELK/EFK** | Elasticsearch + Logstash/Fluent Bit + Kibana |
| **Loki** | Promtail/Fluent Bit + Loki + Grafana |
| **Cloud** | CloudWatch, Stackdriver, Azure Monitor |

```mermaid
flowchart LR
    Apps["App logs (stdout)"] --> Agent["Fluent Bit / Promtail"]
    Agent --> Store["Elasticsearch / Loki"]
    Store --> UI["Kibana / Grafana"]
```
- **Log to stdout**, let the platform (Docker/K8s) ship logs — 12-factor.
- Don't log secrets/PII; redact sensitive fields.

---

## Distributed tracing
A **trace** follows one request across services as **spans**.

```mermaid
sequenceDiagram
    participant U as User
    participant GW as Gateway
    participant S1 as Order Service
    participant S2 as Payment Service
    U->>GW: request (traceId)
    GW->>S1: span A
    S1->>S2: span B (child)
    S2-->>S1: response
    S1-->>GW: response
    GW-->>U: response
```
- **Trace id** propagates via headers (W3C `traceparent`).
- **OpenTelemetry** is the vendor-neutral standard for instrumentation.
- **Jaeger/Zipkin** store and visualize traces.

Spring Boot 3 + OpenTelemetry:
```xml
<dependency>
  <groupId>io.micrometer</groupId>
  <artifactId>micrometer-tracing-bridge-otel</artifactId>
</dependency>
<dependency>
  <groupId>io.opentelemetry</groupId>
  <artifactId>opentelemetry-exporter-otlp</artifactId>
</dependency>
```
```yaml
management:
  tracing:
    sampling:
      probability: 1.0   # 100% in dev, lower in prod
```

---

## Health checks & readiness
```yaml
management:
  endpoint:
    health:
      probes:
        enabled: true    # /actuator/health/liveness & /readiness
```
- **Liveness**: is the app running? (restart if not)
- **Readiness**: can it serve traffic? (remove from load balancer if not)
- Kubernetes uses these probes to restart/route pods.

---

## Alerting
```yaml
# Prometheus alert rule
groups:
  - name: app
    rules:
      - alert: HighErrorRate
        expr: |
          sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
          / sum(rate(http_server_requests_seconds_count[5m])) > 0.05
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "Error rate > 5% for 5 minutes"
```
- Alert on **symptoms** (error rate, latency), not every cause.
- Set `for:` to avoid flapping on brief spikes.
- Route via Alertmanager to Slack/PagerDuty; include runbook links.

```mermaid
flowchart LR
    Metric --> Rule{"Threshold breached for N?"}
    Rule -->|yes| Fire["Alert fires"]
    Fire --> Route["Alertmanager routes"]
    Route --> Oncall["Slack / PagerDuty / runbook"]
```

---

## Golden signals (SRE)
For every service, monitor:
1. **Latency** (p50/p95/p99)
2. **Traffic** (requests/sec)
3. **Errors** (rate of failures)
4. **Saturation** (CPU, memory, queue depth)

---

## Common Pitfalls
- Logging to files inside containers instead of stdout.
- High-cardinality metrics (user IDs as labels) → Prometheus blowup.
- No correlation/trace IDs → can't join logs across services.
- Alerting on causes (CPU) instead of symptoms (latency/errors).
- Sampling 100% of traces in prod (cost/overhead).
- Recording PII/secrets in logs.
- No runbooks → alerts nobody can act on.
- Monitoring only infra, not business KPIs.

## Revision Points
1. Observability = metrics + logs + traces.
2. Micrometer → `/actuator/prometheus` → Prometheus → Grafana.
3. PromQL: `rate()` for counters, `histogram_quantile` for latency.
4. Structured JSON logs + correlation IDs; ship stdout via Fluent Bit/Loki/ELK.
5. OpenTelemetry traces span services and localize latency.
6. Liveness vs readiness probes drive K8s health.
7. Alert on golden signals (latency, traffic, errors, saturation).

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
