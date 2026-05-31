# Warehouse Inventory Reservation System - Architecture & Design Document

This document presents the detailed system architecture, entity design, database modeling, high-concurrency coordination, and the rigorous application of SOLID principles and Design Patterns in the **Warehouse Inventory Reservation System**.

---

## 1. System Overview (Microservices Architecture)

The system is designed as an independent, loosely-coupled **Microservices** architecture applying **Clean Architecture (DDD Style)** combined with **Database-per-Service** to achieve optimal performance, isolated horizontal scaling, and secure transaction boundaries.

```
                         ┌────────────────────────┐
                         │      Client / UI       │
                         └───────────┬────────────┘
                                     │ REST HTTP (JSON)
                                     ▼
             ┌────────────────────────────────────────────────┐
             │              RESERVATION SERVICE               │ (Port: 8080)
             │  - Gateway & public APIs.                      │
             │  - Coordinates State & Factory Patterns.       │
             └───────────────────────┬────────────────────────┘
                                     │ HTTP REST (Spring 6 RestClient)
                                     │ [Synchronous Outbound Port]
                                     ▼
             ┌────────────────────────────────────────────────┐
             │               INVENTORY SERVICE                │ (Port: 8081)
             │  - Manages warehouse physical stocks (SKUs).   │
             │  - Handles distributed locking via Redis.      │
             └────────────────────────────────────────────────┘
```

### Technology Stack:
*   **Backend:** Java 17, Spring Boot 3.5.x.
*   **Database:** PostgreSQL 15 (two isolated instances for database-per-service).
*   **Database Migration:** Liquibase (using SQL-only formatted changesets, `.sql`).
*   **Distributed Lock Coordinator:** Redis 7 (via Redisson library).
*   **Inter-service Communication:** Spring 6 RestClient (fluent HTTP client with custom pooling & connection timeouts).
*   **Containerization & Orchestration:** Docker & Docker Compose.

---

## 2. Database Modeling (Database-per-Service Schema)

Each microservice manages its own separate database to enforce domain boundaries and ensure isolated scalability.

### 2.1 Database: `inventory_db` (Owned by `inventory-service`)
```sql
CREATE TABLE products (
    sku VARCHAR(50) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT
);

CREATE TABLE inventory (
    sku VARCHAR(50) PRIMARY KEY,
    total_stock INT NOT NULL DEFAULT 0,       -- Physical total stock in warehouse
    available_stock INT NOT NULL DEFAULT 0,   -- Sellable stock available for reservation
    reserved_stock INT NOT NULL DEFAULT 0,    -- Temporarily blocked stock (PENDING reservations)
    version BIGINT NOT NULL DEFAULT 0,        -- Version column for optimistic locking fallback
    FOREIGN KEY (sku) REFERENCES products(sku)
);
-- Business Invariant: total_stock = available_stock + reserved_stock
```

### 2.2 Database: `reservation_db` (Owned by `reservation-service`)
```sql
CREATE TABLE reservations (
    id VARCHAR(50) PRIMARY KEY,             -- Unique UUID
    order_id VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,            -- PENDING, CONFIRMED, CANCELLED
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE reservation_items (
    id BIGSERIAL PRIMARY KEY,
    reservation_id VARCHAR(50) NOT NULL,
    sku VARCHAR(50) NOT NULL,               -- Logical reference to Inventory SKU
    quantity INT NOT NULL,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id)
);

CREATE INDEX idx_reservations_order_id ON reservations(order_id);
```

---

## 3. High Concurrency & Zero Overselling Strategy (No Overselling)

Handling simultaneous checkout requests for limited stock without creating race conditions or database deadlock is a core requirement of logistics systems. We enforce safety at two levels:

1.  **Distributed Lock (Redis/Redisson):**
    *   **Deadlock Prevention:** When a transaction locks multiple SKUs, the SKUs are **sorted alphabetically** before lock acquisition (e.g. an order with `B200` and `A100` gets sorted to `["A100", "B200"]`). This guarantees that concurrent threads always acquire locks in the exact same order, completely eliminating database deadlock.
    *   **MultiLock Coordination:** Uses **Redisson MultiLock** to acquire a single lock across all sorted SKU keys simultaneously. If successful, the thread gains execution rights to modify database records.
2.  **Atomic Database Update SQL:**
    *   We bypass the dangerous "read-calculate-write" JVM pattern (which leads to lost updates). Instead, database updates are committed atomically within the engine:
        ```sql
        UPDATE inventory 
        SET available_stock = available_stock - :quantity,
            reserved_stock = reserved_stock + :quantity
        WHERE sku = :sku AND available_stock >= :quantity;
        ```
    *   This SQL query uses PostgreSQL row-level locks. If the updated row count returns `0` (indicating stock shortage), the application immediately rolls back the database transaction and throws `InsufficientStockException`.

---

## 4. SOLID Principles Adherence

The system's codebase is designed for maintainability, clarity, and robust decoupling by strictly adhering to the five SOLID principles:

### 1. Single Responsibility Principle (SRP)
*   **Service Separation:** `reservation-service` is strictly responsible for managing order reservation state. `inventory-service` is strictly responsible for physical stock levels and locking.
*   **Layer Isolation:** Every class has exactly one job. For example:
    *   `ReservationFactory` is solely responsible for creating and validating new reservation aggregates.
    *   `RedissonLockService` is solely responsible for low-level Redis lock interactions.
    *   `SpringRestClientInventoryAdapter` is solely responsible for outbound REST HTTP conversions.

### 2. Open/Closed Principle (OCP)
*   **Order Lifecycle (State Pattern):** To introduce a new reservation state (e.g., `EXPIRED`, `PARTIALLY_REFUNDED`), we simply create a new class implementing the `ReservationState` interface. We **never modify existing state logic** (like `PendingState` or `ConfirmedState`), preventing regression bugs.
*   **External Adapters:** The application layer communicates with the inventory service through the `InventoryClient` interface. If we switch communication from REST to gRPC in the future, we simply build a new adapter implementing `InventoryClient` **without touching any core business use cases**.

### 3. Liskov Substitution Principle (LSP)
*   State implementations of `ReservationState` (`PendingState`, `ConfirmedState`, `CancelledState`) share consistent behavior. If a state is invalid for an operation, it consistently throws `IllegalStateException`, preserving polymorphic contract validity.
*   The `ReservationRepositoryAdapter` is completely substitutable for its abstraction `ReservationRepositoryPort` across all domain use cases without altering any business constraints.

### 4. Interface Segregation Principle (ISP)
*   Instead of declaring a bloated monolithic interface, interfaces are segregated and highly targeted:
    *   `InventoryRepositoryPort` only declares the precise database methods needed for stock checks.
    *   `InventoryClient` declares only three synchronous lifecycle methods: `reserve`, `confirm`, and `cancel`, preventing callers from depending on irrelevant endpoints.

### 5. Dependency Inversion Principle (DIP)
*   This is the backbone of our **Clean Architecture** layout:
    *   The core **Domain Layer** is fully pure, possessing absolutely no imports or dependencies on Spring Framework, Hibernate/JPA, or third-party libraries.
    *   Business Use Cases define outbound abstractions (Ports) like `ReservationRepositoryPort` and `InventoryClient`.
    *   The **Infrastructure Layer** (located on the outer rim of the architecture) depends on the core layers and implements these ports via Adapters (e.g., `ReservationRepositoryAdapter`, `SpringRestClientInventoryAdapter`).
    *   Dependency arrows point strictly inwards towards the Domain, shielding core logic from changes in physical database drivers or networking frameworks.

---

## 5. Design Patterns Applied

### 5.1 State Pattern (Reservation Lifecycle)
*   **Purpose:** Securely manages reservation state transitions. It prevents illegal state actions (e.g. cancelling an already confirmed order).
*   **Mechanics:** `Reservation` delegates transaction lifecycle calls (`confirm()`, `cancel()`) to its active `ReservationState` instance, which executes the transition and updates the status.

### 5.2 Factory Pattern (Reservation Initialization)
*   **Purpose:** Separates complex aggregate initialization and invariant validation from client/service code.
*   **Mechanics:** `ReservationFactory` accepts input requests, runs data sanity checks (e.g., asserting quantities > 0), assigns unique UUIDs, records the creation timestamp, and sets the initial state safely to `PENDING` (via `PendingState`).

### 5.3 Adapter Pattern (Decoupling Ports & Frameworks)
*   **Purpose:** Connects abstract port interfaces with actual runtime technologies.
*   **Mechanics:** 
    *   `SpringRestClientInventoryAdapter` adapts `InventoryClient` calls into REST API requests.
    *   `ReservationRepositoryAdapter` adapts the pure domain `Reservation` aggregate to relational `ReservationEntity` objects for Hibernate storage.

---

## 6. Project Directory Layout (Clean Architecture)

```
warehouse-inventory-reservation-system/
├── inventory-service/
│   ├── src/main/java/com/example/warehouse_inventory/inventory/
│   │   ├── domain/               # Domain Models & Repository Ports
│   │   ├── application/          # Use Case Business Services & Lock Interface
│   │   ├── infrastructure/       # JPA entities, Redisson lock adapter, configuration
│   │   └── presentation/         # API Endpoint controllers for inter-service communication
│   └── src/main/resources/
│       ├── db/changelog/         # Liquibase SQL migration changelogs
│       └── application.properties
│
├── reservation-service/
│   ├── src/main/java/com/example/warehouse_inventory/reservation/
│   │   ├── domain/               # Aggregates, State Pattern classes, Factory, Ports
│   │   ├── application/          # Use Case Services & Outbound Client Interfaces
│   │   ├── infrastructure/       # RestClient wrapper, JPA repository adapter
│   │   └── presentation/         # Client REST Controllers (Public APIs)
│   └── src/main/resources/
│       ├── db/changelog/         # Liquibase SQL migration changelogs
│       └── application.properties
│
└── docker-compose.yml            # Main container orchestrator
```

---

## 7. Testing Strategy

1.  **Service Unit Tests (Mocked - No Spring Context):** To optimize developer workflow and guarantee isolated unit testing, service business logic is tested using JUnit 5 + Mockito without booting the Spring container. Tests execute in milliseconds.
2.  **State Pattern Guards:** Validates lifecycle constraint boundaries.
3.  **Postgres & Redis Integration Test (Testcontainers):**
    *   Uses **Testcontainers** to boot real `postgres:15-alpine` and `redis:7-alpine` Docker containers during testing.
    *   Simulates a high-concurrency race condition: **2 threads concurrently** attempt to reserve 6 units of `A100` from an available stock of 10.
    *   **Asserts:** Exactly 1 reservation succeeds and 1 fails. Validates that final database states inside the PostgreSQL container are mathematically consistent (`available_stock = 4`, `reserved_stock = 6`, `total_stock = 10`), proving total safety against overselling under extreme parallel checkout load.
