# 11 - Microservices with Spring Boot & Spring Cloud — Practice

Source: [11 - Microservices with Spring Boot & Spring Cloud](../../spring/notes/11-microservices.md)

## Practice Exercises

1. **Basic — Register with Eureka.** Create a service annotated with `@EnableDiscoveryClient` and set `eureka.client.service-url.defaultZone=http://localhost:8761/eureka`. Start one Eureka server plus this client.
Expected output: the client appears as `UP` under the Eureka dashboard at `:8761`.

2. **Intermediate — Gateway route.** Add a Spring Cloud Gateway route with predicate `Path=/api/users/**` and `uri: lb://USER-SERVICE`. Send `curl localhost:8080/api/users/1`.
Expected: the request is load-balanced to a registered `USER-SERVICE` instance.

3. **Challenge — Circuit breaker with fallback.** Wrap a slow `InventoryClient.get(sku)` in `@CircuitBreaker(name="inventory", fallbackMethod="fallback")` with `failure-rate-threshold: 50`. Force failures past the threshold.
Expected: calls return `Inventory.unknown(sku)` while `OPEN`, then recover through `HALF_OPEN`.
