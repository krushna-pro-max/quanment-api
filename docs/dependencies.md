# Quanment API — Dependencies Guide

> This document explains every dependency used in the project in simple terms.
> It is written for **beginners** — no prior Spring Boot experience assumed.

---

## What is a Dependency?

A **dependency** is a ready-made library (a `.jar` file) that someone else has written and published,
which you can plug into your project so you don't have to write that code yourself.

In this project, all dependencies are declared inside `pom.xml`. Maven (the build tool) reads that
file and automatically downloads the correct versions from the internet.

---

## Project Identity

```xml
<groupId>com.bridge</groupId>
<artifactId>quanment</artifactId>
<version>0.0.1-SNAPSHOT</version>
```

| Field | Meaning |
|---|---|
| `groupId` | Your organisation's unique name (like a package namespace) |
| `artifactId` | The name of this specific project |
| `version` | Current version. `SNAPSHOT` means it is still in development |

---

## Parent POM

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.4.3</version>
</parent>
```

### What is it?
Think of the **parent POM** as a master settings file that all Spring Boot projects inherit from.

### Why do we use it?
- It automatically manages the **versions** of all Spring Boot dependencies so you don't have to specify a version number for most libraries — they are all guaranteed to work together.
- It configures sensible build defaults (Java compiler settings, test runner, packaging).
- Without this, you would have to manually pick compatible versions for dozens of libraries, which is error-prone.

---

## Java Version

```xml
<properties>
    <java.version>21</java.version>
</properties>
```

The project uses **Java 21**. This is the version of the Java language used to compile and run the code.

---

## Main Dependencies (Runtime)

---

### 1. spring-boot-starter-webmvc

**Category:** Web / REST API

**What it gives you:**
- REST API support (`@RestController`, `@GetMapping`).
- Embedded **Tomcat** web server.
- Jackson (JSON library) for automatic object-to-JSON conversion.

---

### 2. spring-boot-starter-data-jpa

**Category:** Database / ORM

**What it gives you:**
- **JPA / Hibernate:** Maps Java objects to database tables automatically.
- **Spring Data JPA:** Provides "magic" repository interfaces for database operations.

---

### 3. spring-boot-starter-security

**Category:** Security

**What it gives you:**
- Protection for all HTTP endpoints.
- The framework for setting up authentication (who you are) and authorization (what you can do).
- In this project, it is configured to use **JWT (JSON Web Tokens)** for stateless security.

---

### 4. spring-boot-starter-oauth2-client

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>
```

**Category:** Social Login / OAuth2

**What it gives you:**
- Pre-built support for logging in with third-party providers like Google, GitHub, or Facebook.
- Handles the complex OAuth2 protocol (exchanging codes for tokens safely).

**Why we use it:**
We use this to implement **Google Social Login**. It simplifies the communication between our backend and Google's identity servers.

---

### 5. JJWT (JSON Web Token)

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
```

**Category:** Security / JWT

**What it gives you:**
- The ability to create (sign) and verify (read) JSON Web Tokens.
- JWTs are used as "digital passports" — after you log in with Google, the server gives you a JWT which you send with every future request.

**Why we use it:**
It is the industry standard for securing modern, stateless web applications. It allows the server to verify who you are without having to store your session in a database.

---

### 6. dotenv-java

```xml
<dependency>
    <groupId>io.github.cdimascio</groupId>
    <artifactId>dotenv-java</artifactId>
    <version>3.0.0</version>
</dependency>
```

**Category:** Configuration

**What it gives you:**
- Loads environment variables from a simple `.env` file in your project root.

**Why we use it:**
To keep sensitive information (like your Google Client Secret and JWT Secret Key) out of your code. You store them in a `.env` file that is ignored by Git, so they are never accidentally pushed to the internet.

---

### 7. spring-boot-starter-validation

**Category:** Input Validation

**What it gives you:**
- Use of `@NotNull`, `@Min`, `@Max` to check user data.
- Returns `400 Bad Request` automatically if the data sent is invalid.

---

### 8. spring-boot-starter-actuator

**Category:** Monitoring

**What it gives you:**
- `/actuator/health` to check if the app is alive.
- `/actuator/metrics` to see performance data.

---

### 9. H2 Database

**Category:** In-memory Database

**What it gives you:**
- A very fast database that runs inside RAM.
- No installation required. Perfect for development and testing.

---

### 10. Lombok

**Category:** Developer Productivity

**What it gives you:**
- `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` to delete boilerplate code (getters/setters).

---

### 11. springdoc-openapi-starter-webmvc-ui

**Category:** API Documentation

**What it gives you:**
- **Swagger UI**: A visual website (`/api/swagger-ui.html`) where you can see all your API endpoints and try them out directly.

---

## Test Dependencies

---

### 12. spring-boot-starter-webmvc-test
- Faster testing for controllers by only loading the web layer.

### 13. spring-boot-starter-security-test
- Provides `@WithMockUser` to pretend a user is logged in during tests.

---

## Dependency Summary Table

| Dependency | Version | Category | Purpose |
|---|---|---|---|
| `spring-boot-starter-webmvc` | managed | Web | Foundation for the REST API |
| `spring-boot-starter-data-jpa` | managed | Database | Database operations (ORM) |
| `spring-boot-starter-security` | managed | Security | Core security framework |
| `spring-boot-starter-oauth2-client`| managed | Social | Google Social Login |
| `jjwt-api / impl / jackson` | 0.12.3 | Security | JWT creation and validation |
| `dotenv-java` | 3.0.0 | Config | Loads `.env` file variables |
| `h2` | managed | Database | Fast in-memory database |
| `springdoc-openapi` | 3.0.2 | Docs | Interactive Swagger UI |
| `lombok` | managed | Productivity | Removes boilerplate code |

---

## How it works (The Journey of a Request)

1.  **Request arrives**: `spring-boot-starter-webmvc` captures it.
2.  **Security Check**: `spring-boot-starter-security` + `jjwt` check your "passport" (JWT).
3.  **Input Check**: `spring-boot-starter-validation` checks if your data is valid.
4.  **Database**: `spring-boot-starter-data-jpa` saves/reads data from `h2`.
5.  **Environment**: All secrets are safely loaded from `.env` using `dotenv-java`.
6.  **Self-Check**: `spring-boot-starter-actuator` monitors if everything above was healthy.
7.  **Documentation**: `springdoc-openapi` explains all these steps to other developers.
