# PeerIslands — Order Processing System (Java, Spring Boot)

**What it does**
- Create orders with multiple items
- Get order by ID
- List orders (optionally filter by `status`)
- Update status (`PENDING`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`)
- Cancel order (only when `PENDING`)
- Background job runs every 5 minutes to auto-move all `PENDING` orders to `PROCESSING`

## Tech
- Java 17, Spring Boot 3.3
- Spring Web + Validation + Data JPA
- H2 (in-memory) with PostgreSQL mode
- Simple layered design (Controller → Service → Repository, DTO mapping)
- Global error handling + bean validation
- Unit & slice tests

## Run
```bash
mvn spring-boot:run
# app listens on http://localhost:8080
```

## Sample requests
Create an order:
```bash
curl -X POST http://localhost:8080/api/orders   -H "Content-Type: application/json"   -d '{
    "customerName": "Alice",
    "items": [
      {"sku":"SKU-1","name":"Pen","unitPrice":15.50,"quantity":2},
      {"sku":"SKU-2","name":"Notebook","unitPrice":80,"quantity":1}
    ]
  }'
```

Get by id:
```bash
curl http://localhost:8080/api/orders/1
```

List by status:
```bash
curl "http://localhost:8080/api/orders?status=PROCESSING"
```

Update status:
```bash
curl -X PATCH http://localhost:8080/api/orders/1/status   -H "Content-Type: application/json"   -d '{"status":"SHIPPED"}'
```

Cancel:
```bash
curl -X POST http://localhost:8080/api/orders/1/cancel
```

## Notes
- The scheduler is configured with `@Scheduled(cron = "0 */5 * * * *")`.
- Business rules enforced in `OrderService`.
- H2 console at `/h2-console` (JDBC URL: `jdbc:h2:mem:orders`).

## What I used AI for (example talking points)
- **Scaffold & boilerplate**: Generated project skeleton, DTOs, and tests quickly.
- **Edge cases**: Asked for review of cancel-flow rule ordering and optimistic locking placement.
- **Fixes**: Corrected bean validation annotations on records and ensured numeric types use `BigDecimal`.
- **Docs**: Drafted README and cURL examples.
```
# order-processing
