# 02 - Spring Bean Scopes & Configuration — Practice

Source: [02 - Spring Bean Scopes & Configuration](../../spring/notes/02-bean-scopes-config.md)

## Practice Exercises

1. **Basic — Observe prototype scope.** Create a `@Component @Scope("prototype")` bean `IdGenerator` that stores `id = UUID.randomUUID()`. Inject an `ObjectProvider<IdGenerator>` into a singleton `OrderService` and call `provider.getObject().getId()` twice.
   ```java
   // orderService.newId(); orderService.newId();
   ```
   Expected output: two different UUID values (a new instance per request).

2. **Intermediate — Resolve ambiguity with `@Primary`.** Define two `NotificationSender` beans (`EmailSender`, `SmsSender`) and mark `EmailSender` as `@Primary`. Inject `NotificationSender` into `AlertService` with no qualifier and send `"Server down"`. Expected: `Email sent: Server down` (primary bean chosen).

3. **Challenge — Profile-based config.** Create a `PaymentGateway` bean active only under `@Profile("prod")` and another under `@Profile("dev")`. Run with `spring.profiles.active=dev` and call `gateway.pay(100)`. Expected: dev gateway executes (`Dev payment: 100`); prod bean is not created.
