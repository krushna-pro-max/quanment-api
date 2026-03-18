# Quanment API — Technical Documentation

**Project:** Quantity Measurement REST API (UC17)
**Stack:** Spring Boot 3.4.3 · Spring Data JPA · H2 · Google OAuth2 · JWT · Java 21
**Base URL:** `http://localhost:8080/api`

---

## Table of Contents

1. [Architecture Overview](#1-architecture-overview)
2. [Data Flow](#2-data-flow)
3. [API Flow](#3-api-flow)
4. [Data Storage](#4-data-storage)
5. [Package Structure](#5-package-structure)
6. [Layer Responsibilities](#6-layer-responsibilities)
7. [Error Handling Flow](#7-error-handling-flow)
8. [API Reference](#8-api-reference)

---

## 1. Architecture Overview

The application follows a classic **layered (n-tier) architecture** with a **Stateless Security** layer:

```mermaid
flowchart TD
    Client(["🖥️ HTTP Client\nBrowser / Postman / Frontend"])

    Security["🔒 Security Layer\nJwtAuthenticationFilter\n─────────────────────\n• Validates Bearer JWT\n• Populates SecurityContext\n• Rejects 401 if missing/invalid"]

    Controller["🎮 Controller Layer\nQuantityMeasurementController\nAuthController\n─────────────────────\n• Receives HTTP request\n• Validates request body @Valid\n• Delegates to Service\n• Returns ResponseEntity"]

    Service["⚙️ Service Layer\nQuantityMeasurementService\nAuthService / JwtService\n─────────────────────\n• Business logic\n• User Upsert via Google claims\n• JWT Token Generation\n• @Transactional"]

    Repository["🗃️ Repository Layer\nQuantityMeasurementRepository\nUserRepository\n─────────────────────\n• Extends JpaRepository\n• Auto-generated SQL\n• Custom findBy* methods"]

    DB[("💾 H2 In-Memory Database\nTables: measurements, users\n─────────────────────\n• Stored in JVM memory\n• Wiped on app restart")]

    Client -->|HTTP Request + Bearer JWT| Security
    Security -->|Authenticated| Controller
    Controller -->|calls| Service
    Service -->|calls| Repository
    Repository -->|SQL via Hibernate| DB
    DB -->|ResultSet| Repository
    Repository -->|Entity| Service
    Service -->|DTO + JWT| Controller
    Controller -->|ResponseEntity + JSON| Client
```

---

## 2. Data Flow

### 2.1 Inbound Request Flow (Client → Database)

```mermaid
flowchart TD
    A(["Client sends HTTP Request"])
    B["JwtAuthenticationFilter\nvalidates 'Authorization: Bearer ...'"]
    C["DispatcherServlet\nroutes to correct Controller method"]
    D{"@Valid\nvalidation"}
    E["Service Layer\nbusiness logic + toEntity()"]
    F["Repository\nrepository.save / findById / etc."]
    G[("H2 Database\nINSERT / SELECT / UPDATE / DELETE")]
    ERR["GlobalExceptionHandler\n400 Bad Request / 401 Unauth"]

    A --> B
    B -->|Authorized| C
    B -->|Invalid JWT| ERR
    C --> D
    D -->|passes| E
    D -->|fails| ERR
    E --> F
    F -->|Hibernate SQL| G
```

### 2.2 Outbound Response Flow (Database → Client)

```mermaid
flowchart TD
    G[("H2 Database\nreturns ResultSet")]
    F["Hibernate\nmaps rows → Entity objects"]
    E["Service Layer\ntoDto — Entity → QuantityDTO"]
    D["Controller\nwraps in ResponseEntity\nsets HTTP status code"]
    C["Jackson\nserializes DTO → JSON string"]
    A(["Client\nreceives HTTP Response\nstatus + JSON body"])

    G --> F
    F --> E
    E --> D
    D --> C
    C --> A
```

### 2.3 DTO ↔ Entity Mapping

```mermaid
flowchart LR
    subgraph DTO ["QuantityDTO  (API Layer)"]
        d1["operationType"]
        d2["measurementType"]
        d3["value"]
        d4["unitName"]
        d5["isError"]
    end

    subgraph Entity ["QuantityMeasurementEntity  (DB Layer)"]
        e1["operation"]
        e2["measurementType"]
        e3["value → column: measurement_value"]
        e4["unit"]
        e5["isError"]
        e6["id  (auto-generated)"]
        e7["createdAt  (@PrePersist)"]
        e8["updatedAt  (@PreUpdate)"]
    end

    d1 --> e1
    d2 --> e2
    d3 --> e3
    d4 --> e4
    d5 --> e5
```

---

## 3. API Flow

### 3.1 POST /measurements — Create

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: POST /api/measurements\n{value, unitName, measurementType, operationType, isError}
    CT->>CT: @Valid — validate QuantityDTO
    alt Validation fails
        CT-->>C: 400 Bad Request + ErrorResponse
    end
    CT->>S: createMeasurement(dto)
    S->>S: toEntity(dto) → QuantityMeasurementEntity
    S->>R: repository.save(entity)
    R->>DB: INSERT INTO quantity_measurements (...)
    Note over DB: @PrePersist sets createdAt + updatedAt
    DB-->>R: saved entity with generated id
    R-->>S: QuantityMeasurementEntity
    S->>S: toDto(entity) → QuantityDTO
    S-->>CT: QuantityDTO
    CT-->>C: 201 Created + QuantityDTO as JSON
```

### 3.2 GET /measurements — List All

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: GET /api/measurements
    CT->>S: getAllMeasurements()
    S->>R: findAll()
    R->>DB: SELECT * FROM quantity_measurements
    DB-->>R: List of rows
    R-->>S: List<QuantityMeasurementEntity>
    S->>S: stream().map(toDto)
    S-->>CT: List<QuantityDTO>
    CT-->>C: 200 OK + JSON array
```

### 3.3 GET /measurements/{id} — Get by ID

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: GET /api/measurements/1
    CT->>S: getMeasurementById(1L)
    S->>R: findById(1L)
    R->>DB: SELECT * FROM quantity_measurements WHERE id = 1
    DB-->>R: row or empty
    alt Record not found
        S-->>CT: throw ResourceNotFoundException
        CT-->>C: 404 Not Found + ErrorResponse
    else Record found
        R-->>S: QuantityMeasurementEntity
        S->>S: toDto(entity)
        S-->>CT: QuantityDTO
        CT-->>C: 200 OK + QuantityDTO as JSON
    end
```

### 3.4 PUT /measurements/{id} — Update

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: PUT /api/measurements/1\n{value, unitName, measurementType, operationType, isError}
    CT->>CT: @Valid — validate QuantityDTO
    alt Validation fails
        CT-->>C: 400 Bad Request + ErrorResponse
    end
    CT->>S: updateMeasurement(1L, dto)
    S->>R: findById(1L)
    R->>DB: SELECT * FROM quantity_measurements WHERE id = 1
    alt Record not found
        S-->>CT: throw ResourceNotFoundException
        CT-->>C: 404 Not Found + ErrorResponse
    else Record found
        S->>S: entity.setOperation / setValue / etc.
        S->>R: repository.save(entity)
        R->>DB: UPDATE quantity_measurements SET ... WHERE id = 1
        Note over DB: @PreUpdate sets updatedAt
        DB-->>R: updated entity
        R-->>S: QuantityMeasurementEntity
        S->>S: toDto(entity)
        S-->>CT: QuantityDTO
        CT-->>C: 200 OK + updated QuantityDTO as JSON
    end
```

### 3.5 DELETE /measurements/{id} — Delete

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: DELETE /api/measurements/1
    CT->>S: deleteMeasurement(1L)
    S->>R: findById(1L)
    R->>DB: SELECT * FROM quantity_measurements WHERE id = 1
    alt Record not found
        S-->>CT: throw ResourceNotFoundException
        CT-->>C: 404 Not Found + ErrorResponse
    else Record found
        S->>R: deleteById(1L)
        R->>DB: DELETE FROM quantity_measurements WHERE id = 1
        DB-->>R: ok
        R-->>S: void
        S-->>CT: void
        CT-->>C: 204 No Content
    end
```

### 3.6 GET /measurements/errors — Error Records

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: GET /api/measurements/errors
    CT->>S: getErrorMeasurements()
    S->>R: findByIsErrorTrue()
    R->>DB: SELECT * FROM quantity_measurements WHERE is_error = TRUE
    DB-->>R: filtered rows
    R-->>S: List<QuantityMeasurementEntity>
    S->>S: stream().map(toDto)
    S-->>CT: List<QuantityDTO>
    CT-->>C: 200 OK + JSON array (isError=true records only)
```

### 3.7 GET /measurements/type/{type} — Filter by Type

```mermaid
sequenceDiagram
    participant C as Client
    participant CT as Controller
    participant S as Service
    participant R as Repository
    participant DB as H2 Database

    C->>CT: GET /api/measurements/type/LENGTH
    CT->>S: getByType("LENGTH")
    S->>R: findByMeasurementType("LENGTH")
    R->>DB: SELECT * FROM quantity_measurements\nWHERE measurement_type = 'LENGTH'
    DB-->>R: filtered rows
    R-->>S: List<QuantityMeasurementEntity>
    S->>S: stream().map(toDto)
    S-->>CT: List<QuantityDTO>
    CT-->>C: 200 OK + JSON array (LENGTH records only)
```

---

## 4. Data Storage

### 4.1 Database

| Property | Value |
|---|---|
| **Type** | H2 In-Memory (embedded) |
| **JDBC URL** | `jdbc:h2:mem:quanmentdb` |
| **Driver** | `org.h2.Driver` |
| **Username** | `sa` |
| **Password** | *(empty)* |
| **Dialect** | `H2Dialect` (auto-detected by Hibernate) |
| **DDL Mode** | `create-drop` (schema created on start, dropped on stop) |
| **Console** | `http://localhost:8080/api/h2-console` |

> **Note:** All data is lost when the application stops. To persist data across restarts, switch to MySQL or PostgreSQL by changing `application.properties`.

### 4.2 Entity Relationship Diagram

```mermaid
erDiagram
    QUANTITY_MEASUREMENTS {
        BIGINT id PK "Auto-generated primary key"
        VARCHAR operation "e.g. ADD, COMPARE, CONVERT"
        VARCHAR measurement_type "e.g. LENGTH, VOLUME, WEIGHT"
        FLOAT measurement_value "Numeric measurement value"
        VARCHAR unit "e.g. FEET, LITRE, KG"
        BOOLEAN is_error "Error result flag"
        TIMESTAMP created_at "Set on INSERT via @PrePersist"
        TIMESTAMP updated_at "Set on UPDATE via @PreUpdate"
    }
```

### 4.3 Table: `quantity_measurements`

```sql
CREATE TABLE quantity_measurements (
    id                BIGINT          GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    operation         VARCHAR(255)    NOT NULL,
    measurement_type  VARCHAR(255)    NOT NULL,
    measurement_value FLOAT(53)       NOT NULL,
    unit              VARCHAR(255)    NOT NULL,
    is_error          BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP(6),
    updated_at        TIMESTAMP(6)
);

CREATE INDEX idx_operation        ON quantity_measurements (operation);
CREATE INDEX idx_measurement_type ON quantity_measurements (measurement_type);
```

### 4.4 Column Descriptions

| Column | Java Field | Type | Description |
|---|---|---|---|
| `id` | `id` | BIGINT | Auto-incremented primary key |
| `operation` | `operation` | VARCHAR | Operation type (e.g. ADD, COMPARE, CONVERT) |
| `measurement_type` | `measurementType` | VARCHAR | Category (e.g. LENGTH, VOLUME, WEIGHT) |
| `measurement_value` | `value` | FLOAT | Numeric value of the measurement |
| `unit` | `unit` | VARCHAR | Unit of measurement (e.g. FEET, LITRE, KG) |
| `is_error` | `isError` | BOOLEAN | Whether this record represents an error result |
| `created_at` | `createdAt` | TIMESTAMP | Auto-set by `@PrePersist` on insert |
| `updated_at` | `updatedAt` | TIMESTAMP | Auto-set by `@PreUpdate` on every update |

### 4.5 Switching to Production Database

To switch from H2 to MySQL, replace the following in `application.properties`:

```properties
# MySQL configuration
spring.datasource.url=jdbc:mysql://localhost:3306/quanmentdb
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update

# Remove H2 console
# spring.h2.console.enabled=true
```

And add the MySQL driver to `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## 5. Package Structure

```
src/main/java/com/bridge/quanment/
│
├── QuanmentApplication.java              ← Entry point (loads .env into System properties)
│
├── .env                                  ← Secure configuration (not in Git)
│
├── controller/
│   ├── QuantityMeasurementController.java  ← Protected CRUD endpoints
│   └── AuthController.java                 ← Public OAuth2 + Private /me endpoints
│
├── service/
│   ├── QuantityMeasurementService.java   ← Business logic for measurements
│   ├── AuthService.java                  ← Google user upsert + JWT orchestration
│   ├── JwtService.java                   ← JWT generation/validation logic
│   └── GoogleTokenVerifier.java          ← Server-to-Server Google API client
│
├── filter/
│   └── JwtAuthenticationFilter.java      ← JWT security guard (OncePerRequest)
│
├── repository/
│   ├── QuantityMeasurementRepository.java  ← Measurements DB interface
│   └── UserRepository.java               ← User DB interface (by Email/Google ID)
│
├── model/
│   ├── entity/
│   │   ├── QuantityMeasurementEntity.java  ← Maps to measurements table
│   │   └── User.java                     ← Maps to users table
│   └── dto/
│       ├── QuantityDTO.java                ← Measurement request/response
│       ├── AuthResponse.java               ← JWT + Profile response
│       └── GoogleCallbackRequest.java      ← OAuth2 code payload
│
├── exception/
│   ├── GoogleAuthException.java           ← Thrown on Google API failures
│   ├── ResourceNotFoundException.java      ← Thrown when ID not found
│   ├── ErrorResponse.java                  ← Standard error JSON body
│   └── GlobalExceptionHandler.java         ← Global 400/401/500 mapping
│
└── config/
    ├── SecurityConfig.java                 ← Stateless JWT security policy
    ├── CorsConfig.java                     ← Env-driven CORS origin mapping
    └── OpenApiConfig.java                  ← Swagger/OpenAPI with BearerAuth support
```

---

## 6. Layer Responsibilities

```mermaid
flowchart LR
    subgraph Web ["Web Layer"]
        CT["Controller\nHTTP routing\nInput validation\nStatus codes"]
    end

    subgraph Business ["Business Layer"]
        SV["Service\nBusiness logic\nDTO ↔ Entity mapping\n@Transactional"]
    end

    subgraph Persistence ["Persistence Layer"]
        RP["Repository\nSpring Data JPA\nauto SQL generation"]
        EN["Entity\nJPA annotations\n@PrePersist / @PreUpdate"]
    end

    subgraph Support ["Support"]
        DTO["DTO\nAPI contract\n@Valid constraints"]
        EX["GlobalExceptionHandler\nCentralised error formatting"]
        SEC["SecurityConfig\nPermit all — dev mode"]
        OA["OpenApiConfig\nSwagger metadata"]
    end

    DB[("H2 Database")]

    CT <--> DTO
    CT --> SV
    SV <--> DTO
    SV <--> EN
    SV --> RP
    RP <--> EN
    RP --> DB
    CT -.-> EX
    SV -.-> EX
    CT -.-> SEC
    CT -.-> OA
```

| Layer | Class | Responsibility |
|---|---|---|
| **Controller** | `QuantityMeasurementController` | HTTP routing, input validation, status codes |
| **Service** | `QuantityMeasurementService` | Business logic, DTO↔Entity conversion, transactions |
| **Repository** | `QuantityMeasurementRepository` | DB queries via Spring Data JPA |
| **Entity** | `QuantityMeasurementEntity` | JPA-mapped DB record, lifecycle hooks |
| **DTO** | `QuantityDTO` | API contract with validation annotations |
| **Exception** | `GlobalExceptionHandler` | Centralized error formatting |
| **Config** | `SecurityConfig` | Security rules (dev: all permitted) |
| **Config** | `OpenApiConfig` | Swagger UI metadata |

---

## 7. Error Handling Flow

All exceptions are caught by `GlobalExceptionHandler` (`@RestControllerAdvice`) and returned as a structured JSON body.

```mermaid
flowchart TD
    EX["Exception thrown\nin Controller or Service"]

    GEH["GlobalExceptionHandler\n@RestControllerAdvice"]

    E1{"Exception type?"}

    E404["ResourceNotFoundException\n→ 404 Not Found"]
    E400["MethodArgumentNotValidException\n→ 400 Bad Request"]
    E500["Any other Exception\n→ 500 Internal Server Error"]

    RESP["ErrorResponse JSON\n{\n  status: 404,\n  error: 'Not Found',\n  message: '...',\n  timestamp: '...'\n}"]

    CLIENT(["Client receives\nstructured error JSON"])

    EX --> GEH
    GEH --> E1
    E1 --> E404
    E1 --> E400
    E1 --> E500
    E404 --> RESP
    E400 --> RESP
    E500 --> RESP
    RESP --> CLIENT
```

---

## 8. API Reference

**Base URL:** `http://localhost:8080/api`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/auth/google/login` | Public | Get Google OAuth2 Consent URL |
| `POST/GET` | `/auth/google/callback` | Public | Exchange code for JWT |
| `GET` | `/auth/me` | **Bearer JWT** | Get current user profile |
| `POST` | `/auth/logout` | **Bearer JWT** | Logout (client should clear token) |
| `POST` | `/measurements` | **Bearer JWT** | Create measurement |
| `GET` | `/measurements` | **Bearer JWT** | Get all measurements |
| `GET` | `/measurements/{id}` | **Bearer JWT** | Get by ID |
| `PUT` | `/measurements/{id}` | **Bearer JWT** | Update by ID |
| `DELETE` | `/measurements/{id}` | **Bearer JWT** | Delete by ID |
| `GET` | `/measurements/type/{type}` | **Bearer JWT** | Filter by type |
| `GET` | `/actuator/health` | Public | App health status |
| `GET` | `/swagger-ui/index.html`| Public | Swagger UI (Interactive docs) |
| `GET` | `/h2-console` | Public | H2 DB browser |

### QuantityDTO Schema

```json
{
  "value":           5.0,       // required, must be positive
  "unitName":        "FEET",    // required, non-empty
  "measurementType": "LENGTH",  // required, non-empty
  "operationType":   "ADD",     // required, non-empty
  "isError":         false      // optional, default false
}
```

### ErrorResponse Schema

```json
{
  "status":    400,
  "error":     "Validation Failed",
  "message":   "value is required, unitName is required",
  "timestamp": "2026-03-12T10:00:00"
}
```
