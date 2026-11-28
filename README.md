# BankPay Saga Orchestration Demo

A Java 17 / Spring Boot 3.4 / Kafka sample demonstrating an orchestrated bank-transfer Saga.
The orchestrator persists Saga state in H2 and sends commands through Kafka. A participant
listener simulates account-service operations in the same application.

## Prerequisites
- JDK 17+
- Maven 3.9+
- Docker with Docker Compose

## Run
1. Start Kafka:
   ```bash
   docker compose up -d
   ```
2. Start the application:
   ```bash
   mvn spring-boot:run
   ```
3. Check health: http://localhost:8080/actuator/health
4. H2 console: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:file:./data/bankpay`
   - User: `sa`, password empty

## Try a transfer
```bash
curl -i -X POST http://localhost:8080/api/transfers \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: transfer-demo-001' \
  -d '{"fromAccount":"ACC1001","toAccount":"ACC2001","amount":500.00}'
```
The API returns HTTP 202 with a `sagaId`. Poll the status:
```bash
curl http://localhost:8080/api/sagas/<SAGA_ID>
curl http://localhost:8080/api/accounts
```
Seed accounts:
- ACC1001: 10000.00
- ACC2001: 2000.00
- ACC3001: 500.00

## Flow
`STARTED -> FUNDS_RESERVED -> BENEFICIARY_CREDITED -> DEBIT_CONFIRMED -> COMPLETED`

If a step fails after funds are reserved, the orchestrator sends `RELEASE_FUNDS`.
A failure during compensation becomes `COMPENSATION_PENDING` for operational recovery.

## Recovery and important design notes
- Saga state is persisted in `saga_instance`, so the application can inspect in-flight work after restart.
- Commands/events carry unique message IDs; `processed_command` illustrates consumer deduplication.
- Kafka topics are created by the application.
- This is an educational starter, **not production-ready banking software**. For production:
  1. Implement a transactional outbox for every DB state change + Kafka publish. The current demo publishes directly to Kafka, so a process crash between DB commit and publish can lose a message.
  2. Use a separate participant database/service and its own outbox/inbox.
  3. Make account reservation a distinct persisted hold, not an immediate debit; confirm/release the hold exactly once.
  4. Make every command idempotent by a stable business command ID, not a newly generated message ID on every retry.
  5. Add retry/backoff, dead-letter topics, timeout handling, reconciliation, authentication, authorization, audit ledger, metrics, tracing, and integration tests.
  6. Handle concurrent reuse of an Idempotency-Key with a database unique constraint and translate duplicate-key races into the existing Saga response.
  7. Configure Kafka replication, security, TLS, ACLs, and durable storage for the target environment.

## API
- `POST /api/transfers` (requires `Idempotency-Key`)
- `GET /api/sagas/{sagaId}`
- `GET /api/accounts`

The demo intentionally keeps participant logic in-process to make the Saga sequence easy to run locally.
