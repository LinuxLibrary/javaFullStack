# 11 - Microservices with Spring Boot & Spring Cloud

## Overview
Microservices architecture splits an application into small, independently
deployable services communicating over the network (HTTP/REST, messaging). Spring
Boot + Spring Cloud provide the building blocks: service discovery, config,
gateways, resilience, and tracing.

## Why it matters
- Enables independent scaling and deployment.
- Different teams own different services.
- Introduces distributed-systems challenges (latency, failure, consistency).

## Diagram — Microservices topology
```mermaid
flowchart TD
    Client --> Gateway["API Gateway"]
    Gateway --> Users[User Service]
    Gateway --> Orders[Order Service]
    Gateway --> Products[Product Service]
    Users --> UDB[(User DB)]
    Orders --> ODB[(Order DB)]
    Products --> PDB[(Product DB)]
    Users -.->|events| Kafka[(Message Broker)]
    Orders -.-> Kafka
    Gateway --> Discovery["Service Discovery (Eureka)"]
    Discovery -.-> Users
    Discovery -.-> Orders
    Discovery -.-> Products
```

## Monolith vs microservices
| Aspect | Monolith | Microservices |
|--------|----------|---------------|
| Deployment | Single unit | Independent |
| Scaling | Whole app | Per service |
| Data | Shared DB | DB per service |
| Complexity | Simpler | Distributed complexity |
| Team | Coupled | Autonomous |

> Start with a monolith; split when justified.

## Service discovery (Eureka)
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
</dependency>
```
```java
@EnableEurekaServer
@SpringBootApplication
public class DiscoveryServer { }
```
Clients register automatically and look up instances by service name.

## API Gateway (Spring Cloud Gateway)
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://USER-SERVICE
          predicates:
            - Path=/api/users/**
        - id: order-service
          uri: lb://ORDER-SERVICE
          predicates:
            - Path=/api/orders/**
```
- Single entry point, routing, auth, rate limiting, CORS.

## Centralized configuration
- Spring Cloud Config Server serves externalized config from Git.
```yaml
spring:
  cloud:
    config:
      uri: http://config-server:8888
```

## Resilience4j (circuit breaker, retries, bulkhead)
```java
@CircuitBreaker(name = "inventory", fallbackMethod = "fallback")
public Inventory check(String sku) {
    return inventoryClient.get(sku);
}

public Inventory fallback(String sku, Throwable ex) {
    return Inventory.unknown(sku);
}
```
```yaml
resilience4j:
  circuitbreaker:
    instances:
      inventory:
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10s
```

### Circuit breaker states
```mermaid
stateDiagram-v2
    [*] --> Closed
    Closed --> Open: failure rate > threshold
    Open --> HalfOpen: wait duration
    HalfOpen --> Closed: success
    HalfOpen --> Open: failure
```

## Inter-service communication
- **REST** via `RestClient`/`WebClient`/`Feign`.
- **Messaging** (Kafka/RabbitMQ) for async, decoupled flows.

```java
@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @GetMapping("/api/inventory/{sku}")
    Inventory get(@PathVariable String sku);
}
```

## Distributed tracing
- Generate/propagate a trace ID across services.
- **Micrometer Tracing** + Zipkin/Jaeger.
- Log correlation IDs with MDC.

## Saga pattern (distributed transactions)
```mermaid
sequenceDiagram
    participant O as Order
    participant P as Payment
    participant I as Inventory
    O->>P: charge
    P-->>O: ok
    O->>I: reserve
    I-->>O: failed
    O->>P: refund (compensation)
```
- No distributed 2PC; each service has a local transaction + compensating
  actions.

## Twelve-factor & containers
- Config in env vars.
- Stateless processes.
- Logs to stdout.
- Build once, deploy anywhere (Docker images).

## Common Pitfalls
- Sharing a database across services (hidden coupling).
- Chatty synchronous calls → latency cascade.
- No circuit breaker/timeouts → cascading failures.
- Distributed monolith (services deployed together).
- Ignoring observability.

## Revision Points
1. Microservices = independent services + network communication.
2. Discovery (Eureka), Gateway, Config, Resilience4j, tracing.
3. DB per service; async events for decoupling.
4. Circuit breaker prevents cascading failures.
5. Sagas replace distributed transactions.

## Practice Exercises

1. **Basic — Register with Eureka.** Create a service annotated with `@EnableDiscoveryClient` and set `eureka.client.service-url.defaultZone=http://localhost:8761/eureka`. Start one Eureka server plus this client.
Expected output: the client appears as `UP` under the Eureka dashboard at `:8761`.

2. **Intermediate — Gateway route.** Add a Spring Cloud Gateway route with predicate `Path=/api/users/**` and `uri: lb://USER-SERVICE`. Send `curl localhost:8080/api/users/1`.
Expected: the request is load-balanced to a registered `USER-SERVICE` instance.

3. **Challenge — Circuit breaker with fallback.** Wrap a slow `InventoryClient.get(sku)` in `@CircuitBreaker(name="inventory", fallbackMethod="fallback")` with `failure-rate-threshold: 50`. Force failures past the threshold.
Expected: calls return `Inventory.unknown(sku)` while `OPEN`, then recover through `HALF_OPEN`.
