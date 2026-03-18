# BRD: UC17 — Quanment Spring Boot REST API

## 1. Feature Overview

Transform the Quantity Measurement application into a full **Spring Boot REST service** secured by **Google OAuth2** and **JWT**. The application uses **Spring Data JPA** for persistence and provides a stateless, environment-configurable architecture.

---

## 2. Functional Requirements

| # | User Story |
|---|---|
| FR-1 | As a client, I can perform CRUD operations on quantity measurements via REST endpoints. |
| FR-2 | As a developer, entities are persisted via Spring Data JPA (no raw JDBC). |
| FR-3 | As a user, I can securely log in using **Google Social Login**. |
| FR-4 | As an authenticated user, I receive a **JWT (JSON Web Token)** to access protected measurement APIs. |
| FR-5 | As a developer, I can manage all secrets and configurations via a **`.env`** file. |
| FR-6 | As a client, I receive consistent error responses in JSON when inputs are invalid or auth fails. |
| FR-7 | As a developer, I can view interactive API documentation via **Swagger UI**. |
| FR-8 | As an operator, I can monitor application health via **Spring Actuator**. |

---

## 3. Data Models

### `User` (Identity Entity)
Stores users provisioned from Google OAuth2. Key fields: `email`, `name`, `googleSubjectId`, `pictureUrl`.

### `QuantityMeasurementEntity` (Domain Entity)
Stores measurement records. Key fields: `operation`, `measurementType`, `value`, `unit`, `isError`.

---

## 4. Security Architecture

-   **Authentication**: Google OAuth2 (Authorization Code Flow).
-   **Authorization**: Stateless JWT-based Bearer authentication.
-   **Session Policy**: `SessionCreationPolicy.STATELESS` (No server-side sessions).
-   **Configuration**: Environment-driven via `dotenv-java`.

---

## 5. API Surface

Base path: `/api`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/auth/google/login` | Public | Get Google Login URL |
| `POST` | `/auth/google/callback` | Public | Exchange code for JWT |
| `GET` | `/auth/me` | JWT | Get current user profile |
| `GET` | `/measurements/**` | JWT | All measurement CRUD operations |
| `GET` | `/actuator/health` | Public | App health status |
| `GET` | `/swagger-ui/**` | Public | Interactive API documentation |

---

## 6. Non-Functional Requirements

| Concern | Requirement |
|---|---|
| **Security** | JWT Bearer Authentication + OAuth2 |
| **Configuration** | Zero-code secret management via `.env` |
| **Validation** | Bean Validation (`@Valid`) on all request bodies |
| **Monitoring** | Spring Actuator coverage |
| **Portability** | H2 for dev; MySQL/PostgreSQL support via properties |

---

## 7. Package Structure

```
com.bridge.quanment/
├── QuanmentApplication.java (main entry + .env loader)
├── controller/ (Auth & Measurements)
├── service/ (Auth, JWT, Token Verification, Measurements)
├── filter/ (JwtAuthenticationFilter)
├── repository/ (User & Measurements)
├── model/ (Entities & DTOs)
├── exception/ (Global handlers & Custom exceptions)
└── config/ (Security, CORS, OpenAPI)
```
