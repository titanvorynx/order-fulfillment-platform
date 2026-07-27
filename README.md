# Order Fulfillment Platform

A distributed order fulfillment system built around the problem most backend portfolios avoid: **coordinating a business transaction across three independent services that each own their own database, with no shared transaction and no central orchestrator.**

Three Spring Boot 3 microservices — `order-service`, `inventory-service`, `payment-service` — coordinate through Kafka using a **choreographed Saga with explicit compensating transactions**. Each service is built with hexagonal architecture, has its own PostgreSQL database, and reacts to events independently. There is no service that calls another service directly over HTTP. There is no distributed transaction. Consistency is eventual, and the code is honest about that.

## The problem this solves

An order touches three concerns that cannot live in one database: **can we fulfill it** (inventory), **can we charge for it** (payment), and **what do we tell the customer** (order status). A single ACID transaction across three services doesn't exist without something like distributed two-phase commit, which nobody actually runs in production because it doesn't survive a network partition. The Saga pattern is the real answer: each step commits locally and publishes a fact; if a later step fails, a compensating action undoes the earlier one. This repository is a working implementation of that, not a diagram of it.

## The flow

```
1. Client → order-service          POST /api/v1/orders
                                    Order saved as PENDING, publishes OrderCreated

2. inventory-service consumes OrderCreated
     stock available  → reserve it, publish InventoryReserved (order id + amount + customer, carried forward)
     stock insufficient → publish InventoryRejected

3a. order-service consumes InventoryRejected → Order marked FAILED. Done. Nothing to undo.

3b. payment-service ALSO consumes InventoryReserved directly (choreography, not orchestration)
     funds sufficient   → charge the account, publish PaymentCompleted
     funds insufficient → publish PaymentFailed

4a. order-service consumes PaymentCompleted → Order marked CONFIRMED. Done.

4b. order-service consumes PaymentFailed → Order marked CANCELLED, publishes OrderCancelled
      (this is the compensating trigger)

5. inventory-service consumes OrderCancelled → releases the exact reservation tied to that
      order id, returning stock to available. The compensation undoes step 2 precisely.
```

Every service reacts to events on its own; nothing tells `payment-service` what to do next. That's the difference between choreography and orchestration, and it's a deliberate choice here — it means any service can be replaced or scaled independently as long as it honors the event contract.

## What's actually hard here, and how it's handled

**Idempotent consumers.** Kafka guarantees at-least-once delivery, not exactly-once. A rebalance, a slow consumer, or a network blip can and will redeliver a message. Every consuming service has a `processed_events` table keyed by event id; before acting on a message, it checks whether that id was already handled, and skips it if so. This is tested directly — see `InventorySagaIT.duplicateOrderCreatedEventIsProcessedOnlyOnce`.

**Manual offset commits.** Every listener uses `AckMode.MANUAL_IMMEDIATE` and only acknowledges after the business logic and the idempotency record both succeed. If the process crashes mid-handling, the message is redelivered instead of silently lost.

**A real compensating transaction, not a rollback.** `inventory-service` doesn't just "undo something" when an order is cancelled — it looks up the specific `Reservation` row created for that order id and reverses exactly that quantity. This is deliberate: compensating transactions in a Saga are new forward-moving operations with their own logic, not a magic undo.

**Producer-side idempotence.** Every Kafka producer is configured with `enable.idempotence=true` and `acks=all`, so a producer-side retry after a network blip can't create duplicate messages at the broker level either.

**Distributed tracing across all three services.** Micrometer Tracing with the OpenTelemetry bridge is wired into all three services, exporting to Zipkin. A single order's journey — REST call, Kafka publish, cross-service consume, database write, next publish — shows up as one connected trace, not three disconnected logs you have to correlate by hand.

**Metrics.** Each service exposes `/actuator/prometheus`; Prometheus scrapes all three, Grafana is pre-wired to the same Prometheus instance as a datasource.

## Architecture (identical shape across all three services)

```
domain/          business rules — Order/Stock/Account, no Spring, no Kafka, no JPA
application/
  port/in/       use cases
  port/out/      contracts for persistence and for publishing events
  service/       orchestration logic, framework-free
infrastructure/
  adapter/in/web/        REST controller (order-service only)
  adapter/in/messaging/  Kafka listeners, manual ack, idempotency check
  adapter/out/persistence/  JPA entities and repositories
  adapter/out/messaging/    Kafka publisher, event contracts
  config/                Kafka consumer factory, Spring Security (order-service)
```

Each service defines its own event records rather than sharing a library. That's intentional: the JSON payload is the contract between services, not shared Java code, so the three services can evolve and deploy independently — which is the entire point of doing this as microservices instead of a modular monolith.

## Running it

Requires Docker and Docker Compose.

```bash
docker compose up --build
```

This starts Kafka (KRaft mode, no Zookeeper), three PostgreSQL instances, Zipkin, Prometheus, Grafana, and the three services. First boot takes a few minutes while Maven resolves dependencies inside the build containers.

| Component | URL |
|---|---|
| order-service | http://localhost:8081 |
| inventory-service (read-only stock endpoint) | http://localhost:8082 |
| payment-service | http://localhost:8083 |
| Zipkin (traces) | http://localhost:9411 |
| Prometheus | http://localhost:9090 |
| Grafana (admin/admin, or anonymous viewer) | http://localhost:3000 |

Seed data on first boot:
- Inventory: `demo-widget` (100 units available), `limited-edition-gadget` (2 units — easy to trigger a rejection)
- Payment accounts: `demo-customer` (€500 balance), `broke-customer` (€5 balance — easy to trigger a decline)

## Trying all three saga outcomes

`order-service` is the only public endpoint and requires a JWT with the `orders:write` scope:

```bash
TOKEN=$(python3 scripts/generate_token.py "orders:write")
```

**Happy path — confirmed order:**
```bash
curl -X POST http://localhost:8081/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"customerId":"demo-customer","productId":"demo-widget","quantity":3,"amount":30.00,"currency":"EUR"}'
```
Poll `GET /api/v1/orders/{id}` — it should move PENDING → AWAITING_PAYMENT → CONFIRMED within a couple of seconds.

**Inventory rejects — order fails, nothing to compensate:**
```bash
curl -X POST http://localhost:8081/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"customerId":"demo-customer","productId":"limited-edition-gadget","quantity":50,"amount":500.00,"currency":"EUR"}'
```
Order goes PENDING → FAILED.

**Payment declines — the compensating transaction fires:**
```bash
curl -X POST http://localhost:8081/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"customerId":"broke-customer","productId":"demo-widget","quantity":1,"amount":9999.00,"currency":"EUR"}'
```
Order goes PENDING → AWAITING_PAYMENT → CANCELLED. Check `GET http://localhost:8082/api/v1/stock/demo-widget` before and after — the reserved unit is released back to `availableQuantity` once the compensation completes. Then check Zipkin for this order id: you'll see the full chain, including the compensating leg back into `inventory-service`.

## Testing

```bash
cd order-service && mvn verify
cd inventory-service && mvn verify
cd payment-service && mvn verify
```

Each service has domain unit tests (state machine transitions, business rule violations) and an application-layer unit test with mocked ports (Mockito). `inventory-service` additionally carries `InventorySagaIT`: a Testcontainers-backed integration test that spins up **real Kafka and real PostgreSQL**, publishes actual `OrderCreated` JSON events onto the real topic, and asserts on the real `InventoryReserved`/`InventoryRejected` events produced in response — including a test that publishes the same event id twice and verifies it's only processed once. This is the one that actually proves the choreography works, not just that the classes compile.

CI runs all three services' test suites in a GitHub Actions matrix on every push and pull request (`.github/workflows/ci.yml`), including the Testcontainers tests — GitHub's `ubuntu-latest` runners ship with Docker preinstalled, so no extra setup is needed.

## Kubernetes

The `k8s/` folder has a Deployment, Service, ConfigMap, and Secret per service. These assume Kafka and PostgreSQL are provided externally (a managed Kafka service, RDS, Cloud SQL, or a cluster-installed Strimzi/operator setup) rather than hand-rolling stateful infrastructure in raw YAML — that's how these are actually run in production, and it keeps the manifests focused on the part that's this project's own code.

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/order-service/
kubectl apply -f k8s/inventory-service/
kubectl apply -f k8s/payment-service/
```

Replace the `ghcr.io/YOUR_GITHUB_USERNAME/...` image references with wherever your CI publishes images.

## What would change for production

- Choreography works well for three services; past five or six, the hidden coupling between "who reacts to what" gets hard to reason about, and a visible orchestrator (Temporal, or a dedicated saga orchestrator service) would replace some of the choreography.
- The JWT secret would move to an external identity provider issuing RS256 tokens with JWKS rotation, same as any of these services exposed publicly.
- Kafka and PostgreSQL would be managed services, not containers — the Kubernetes manifests already assume this.
- `processed_events` rows accumulate forever as written; production would add a retention job or a bounded window, since only recent dedupe actually matters.
