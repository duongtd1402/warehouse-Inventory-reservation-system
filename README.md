# Warehouse Inventory Reservation System

A high-concurrency, horizontally scalable warehouse inventory reservation system simulating real logistics systems. Built using **Microservices** and **Clean Architecture (DDD Style)** to guarantee zero overselling (**No Overselling**) and complete transaction tracking.

---

## 1. System Design & Architecture
The system incorporates enterprise-grade software engineering best practices:
1.  **Microservices Architecture (Loose Coupling):** Decomposed into two independent services:
    *   `inventory-service` (Port 8081): Manages warehouse physical stocks, protected by high-performance distributed locks.
    *   `reservation-service` (Port 8080): Governs reservation lifecycles and transactions.
2.  **API Gateway / BFF (Backends-for-Frontends) Pattern:** The `reservation-service` acts as the single gateway for clients on port **8080**. It handles reservation logic natively and routes stock inquiries to the internal `inventory-service` transparently.
3.  **Clean Architecture (DDD Style):** Packages are strictly layered into `domain`, `application`, `infrastructure`, and `presentation`. The core Domain models are completely pure and free of framework/ORM dependencies.
4.  **Database-per-Service (Liquibase SQL-only):** Each service has its own dedicated PostgreSQL database instance. All database schema migrations are managed via **Liquibase SQL-only Formatted Changesets (`.sql`)**. No XML configuration is used.
5.  **Spring 6 RestClient (Resilient HTTP):** Outbound communication from `reservation-service` to `inventory-service` is made synchronously using Spring 3.x Native Fluent `RestClient`, optimized with connection pooling and timeouts.
6.  **No Overselling (Distributed Lock + Atomic SQL):**
    *   **Deadlock Prevention:** Skus in a reservation request are sorted alphabetically before lock acquisition.
    *   **MultiLock:** Uses **Redisson MultiLock** to acquire distributed locks across multiple SKU keys on Redis concurrently.
    *   **Atomic CSD Updates:** Stock is updated atomically inside the database engine using row-level locking SQL:
        `UPDATE inventory SET available_stock = available_stock - :quantity, reserved_stock = reserved_stock + :quantity WHERE sku = :sku AND available_stock >= :quantity;`
7.  **Design Patterns:**
    *   **State Pattern:** Manages reservation state transition lifecycles (`PENDING` -> `CONFIRMED` or `CANCELLED`).
    *   **Factory Pattern:** Safely initializes `Reservation` aggregates with validation and UUIDs.
    *   **Adapter Pattern:** Bridges ports (interfaces) in domain/application layers with database ORM adapters and HTTP client wrappers.

---

## 2. Quick Start Guide (Docker Compose)

The environment bundles PostgreSQL x2, Redis, Liquibase migrations, and both Spring Boot Microservices. Start the entire cluster with a single command:

```bash
docker compose down -v && docker compose up --build
```

Once successfully started:
*   `reservation-service` (Public Entrypoint) listens at: `http://localhost:8080`
*   `inventory-service` (Internal Service) listens at: `http://localhost:8081`
*   PostgreSQL for Inventory exposed at port: `5431`
*   PostgreSQL for Reservation exposed at port: `5432`
*   Redis Coordinator exposed at port: `6379`

---

## 3. Public REST API Endpoints

All actions are performed through the public entry point on the `reservation-service` (Port `8080`):

### 3.1. Create a Reservation (Reserve Stock)
*   **API:** `POST http://localhost:8080/reservations`
*   **Request Body:**
    ```json
    {
      "orderId": "ORD-1001",
      "items": [
        { "sku": "A100", "quantity": 5 },
        { "sku": "B200", "quantity": 3 }
      ]
    }
    ```
*   **Response (201 Created):**
    ```json
    {
      "reservationId": "e0be634d-0907-45bb-bf53-d0ab5940f78c",
      "status": "PENDING"
    }
    ```

### 3.2. Get Reservation Details
*   **API:** `GET http://localhost:8080/api/v1/reservations/{reservationId}`
*   **Response (200 OK):**
    ```json
    {
      "id": "e0be634d-0907-45bb-bf53-d0ab5940f78c",
      "orderId": "ORD-1001",
      "status": "PENDING",
      "createdAt": "2026-05-31T09:22:47.978267",
      "items": [{ "sku": "A100", "quantity": 5 }]
    }
    ```

### 3.3. Get Current Stock for a SKU (Gateway Routed)
*   **API:** `GET http://localhost:8080/api/v1/inventory/{sku}`
*   **Response (200 OK):**
    ```json
    {
      "sku": "A100",
      "totalStock": 100,
      "availableStock": 95,
      "reservedStock": 5
    }
    ```

### 3.4. Confirm Reservation (Triggers physical stock deduction)
*   **API:** `POST http://localhost:8080/reservations/{reservationId}/confirm`
*   **Response (200 OK):** (Transitions status to `CONFIRMED`. `total_stock` and `reserved_stock` are decremented in the inventory service).

### 3.5. Cancel Reservation (Releases reserved stock back to available)
*   **API:** `POST http://localhost:8080/reservations/{reservationId}/cancel`
*   **Response (200 OK):** (Transitions status to `CANCELLED`. `reserved_stock` is returned to `available_stock` in the inventory service).

---

## 4. Test Suite Execution (JUnit 5 & Testcontainers)

We have built a comprehensive and professional test suite:
*   **State Pattern Tests:** Asserts all valid and invalid reservation lifecycle state guards (e.g. confirming a cancelled order throws `IllegalStateException`).
*   **Service Unit Tests (Mocked - No Spring Context):** Pure unit tests running on high-speed mock environments without loading the heavy Spring Container context.
*   **Integration Tests with Testcontainers (Postgres & Redis):** Launches actual, isolated PostgreSQL and Redis Docker containers to execute a concurrent multi-threaded race-condition test where two requests for 6 items are made against a stock of 10. Asserts exactly one succeeds and one is rejected.

To run the complete test suite locally (H2 database for unit tests, Docker Testcontainers for integration tests):

```bash
./mvnw clean test
```

---

## 5. In-Depth Architecture Design
For a detailed analysis of our SOLID adherence, design patterns, database modeling and class diagrams, please refer to: [ARCHITECTURE.md](./ARCHITECTURE.md)
