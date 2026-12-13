# 14 - Actuator, Observability & Production Readiness

## Overview
Spring Boot Actuator exposes production-ready endpoints for health checks,
metrics, environment info, and more. Combined with Micrometer, it provides
observability (metrics, tracing, logging) for monitoring and operations.

## Why it matters
- Kubernetes/load balancers need health/liveness/readiness probes.
- Metrics drive alerting and capacity planning.
- Tracing helps debug distributed systems.

## Diagram — Observability pillars
```mermaid
flowchart TD
    Obs[Observability] --> Metrics["Metrics (Micrometer)"]
    Obs --> Logs["Logs (SLF4J/Logback)"]
    Obs --> Traces["Traces (Micrometer Tracing)"]
    Metrics --> Prom["Prometheus"]
    Traces --> Zipkin["Zipkin / Jaeger"]
    Logs --> ELK["ELK / Loki"]
    Prom --> Grafana
```

## Dependency
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

## Key endpoints
| Endpoint | Purpose |
|----------|---------|
| `/actuator/health` | Health status |
| `/actuator/info` | App info |
| `/actuator/metrics` | Metrics |
| `/actuator/prometheus` | Prometheus format |
| `/actuator/env` | Environment (secure it!) |
| `/actuator/beans` | Bean definitions |
| `/actuator/mappings` | Request mappings |
| `/actuator/loggers` | Change log levels at runtime |
| `/actuator/threaddump`, `/heapdump` | Diagnostics |

## Exposing endpoints
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when_authorized
```

## Health checks
```java
@Component
public class DbHealthIndicator implements HealthIndicator {
    private final DataSource ds;
    public DbHealthIndicator(DataSource ds) { this.ds = ds; }

    @Override
    public Health health() {
        try (Connection c = ds.getConnection()) {
            return Health.up().withDetail("db", "reachable").build();
        } catch (SQLException e) {
            return Health.down(e).build();
        }
    }
}
```

## Kubernetes probes
```yaml
management:
  endpoint:
    health:
      probes:
        enabled: true
```
- Liveness: `/actuator/health/liveness`
- Readiness: `/actuator/health/readiness`

## Custom metrics
```java
@Service
public class OrderService {
    private final Counter orders;

    public OrderService(MeterRegistry registry) {
        this.orders = Counter.builder("orders.created")
            .description("Orders created")
            .register(registry);
    }

    public void create() { orders.increment(); }
}
```

## Prometheus + Grafana
```yaml
management:
  metrics:
    export:
      prometheus:
        enabled: true
```
```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'shop'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['shop:8080']
```

## Structured logging
```yaml
logging:
  pattern:
    console: '{"ts":"%d{ISO8601}","level":"%level","logger":"%logger","msg":"%msg"}%n'
```
Better: use a JSON encoder (Logstash encoder) for machine-readable logs.

## Correlation IDs (MDC)
```java
@Component
public class CorrelationFilter extends OncePerRequestFilter {
    protected void doFilterInternal(HttpServletRequest req,
            HttpServletResponse res, FilterChain chain) throws ... {
        String id = Optional.ofNullable(req.getHeader("X-Correlation-Id"))
            .orElse(UUID.randomUUID().toString());
        MDC.put("correlationId", id);
        res.setHeader("X-Correlation-Id", id);
        try { chain.doFilter(req, res); }
        finally { MDC.clear(); }
    }
}
```

## Production readiness checklist
- Externalized config + secrets.
- Health/readiness probes.
- Metrics + dashboards + alerting.
- Structured logs with correlation IDs.
- Graceful shutdown.
- Timeouts/retries/circuit breakers.
- DB migrations (Flyway/Liquibase).
- Resource limits and JVM tuning.
- HTTPS and security headers.

## Graceful shutdown
```yaml
server:
  shutdown: graceful
spring:
  lifecycle:
    timeout-per-shutdown-phase: 30s
```

## Common Pitfalls
- Exposing all actuator endpoints publicly (security risk).
- `/actuator/env` or `/heapdump` leaking secrets.
- No liveness/readiness → bad rolling updates.
- High-cardinality metric labels (explodes memory).
- Logging sensitive data.

## Revision Points
1. Actuator = production endpoints (health, metrics, etc.).
2. Micrometer = metrics facade; Prometheus/Grafana to visualize.
3. Enable liveness/readiness probes for Kubernetes.
4. Structured logs + correlation IDs.
5. Secure and selectively expose actuator.

## Practice Exercises

1. **Basic — Expose health and metrics.** Add `spring-boot-starter-actuator` and set `management.endpoints.web.exposure.include=health,info,metrics,prometheus`. Request the endpoints.
Expected output: `/actuator/health` returns `{"status":"UP"}` and `/actuator/prometheus` returns metric text.

2. **Intermediate — Custom health indicator.** Implement a `HealthIndicator` that checks a downstream URL; simulate the URL being unreachable.
Expected: `/actuator/health` reports `DOWN` with a detail describing the failure.

3. **Challenge — Business metric + correlation.** Register a `Counter` `orders.created`, increment it per order, and add a filter that copies `X-Correlation-Id` into MDC. Create 3 orders.
Expected: `/actuator/metrics/orders.created` shows `3.0` and log lines carry the correlation id.
