# Software Requirements Document (SRD)
## Feature: Login with Google
### Stack: Spring Boot (Backend) + ReactJS (Frontend)

---


## Table of Contents

1. [Introduction](#1-introduction)
2. [Scope](#2-scope)
3. [System Overview](#3-system-overview)
4. [Functional Requirements](#4-functional-requirements)
5. [Non-Functional Requirements](#5-non-functional-requirements)
6. [System Architecture](#6-system-architecture)
7. [Technology Stack](#7-technology-stack)
8. [Google OAuth2 Flow](#8-google-oauth2-flow)
9. [Backend Design – Spring Boot](#9-backend-design--spring-boot)
10. [Frontend Design – ReactJS](#10-frontend-design--reactjs)
11. [API Specifications](#11-api-specifications)
12. [Database Design](#12-database-design)
13. [Security Requirements](#13-security-requirements)
14. [Error Handling](#14-error-handling)
15. [Testing Requirements](#15-testing-requirements)
16. [Deployment Considerations](#16-deployment-considerations)
17. [Glossary](#17-glossary)

---

## 1. Introduction

This document describes the software requirements for implementing **"Login with Google"** (OAuth 2.0 / OpenID Connect) functionality in a web application that uses:

- **Backend:** Spring Boot (Java)
- **Frontend:** ReactJS

The feature allows users to authenticate using their existing Google accounts, eliminating the need to create and manage separate credentials for the application.

---

## 2. Scope

### 2.1 In Scope

- Google OAuth 2.0 authorization code flow
- JWT-based session management after Google authentication
- User registration on first-time Google login (auto-provisioning)
- User profile retrieval from Google (name, email, avatar)
- Secure token storage on the frontend
- Backend token validation and issuance
- Logout functionality

### 2.2 Out of Scope

- Traditional username/password login
- Other social logins (Facebook, GitHub, etc.)
- Two-factor authentication (2FA)
- Role-based access control (RBAC) beyond basic authenticated/unauthenticated states
- Mobile (iOS/Android) support

---

## 3. System Overview

The system enables a user to click a **"Sign in with Google"** button on the React frontend, get redirected to Google's OAuth consent screen, and upon successful authorization, receive a JWT token from the Spring Boot backend. Subsequent API calls use this JWT for authenticated access.

---

## 4. Functional Requirements

### 4.1 Authentication

| ID | Requirement |
|----|-------------|
| FR-01 | The system shall display a "Sign in with Google" button on the login page. |
| FR-02 | Clicking the button shall redirect the user to Google's OAuth 2.0 consent screen. |
| FR-03 | After Google authorization, the backend shall exchange the authorization code for Google tokens. |
| FR-04 | The backend shall verify the Google ID token signature and claims. |
| FR-05 | On successful verification, the backend shall issue an application-specific JWT. |
| FR-06 | The JWT shall contain the user's ID, email, name, and roles. |

### 4.2 User Provisioning

| ID | Requirement |
|----|-------------|
| FR-07 | If a user authenticates via Google for the first time, the system shall automatically create a user record in the database. |
| FR-08 | If the user already exists (matched by email), the system shall update their profile with the latest Google data. |
| FR-09 | The system shall store the user's Google Subject ID (`sub`) for future lookups. |

### 4.3 Session Management

| ID | Requirement |
|----|-------------|
| FR-10 | The frontend shall store the JWT securely (HttpOnly cookie or memory, not localStorage). |
| FR-11 | The JWT shall expire after a configurable duration (default: 1 hour). |
| FR-12 | A refresh token mechanism shall allow extending the session without re-authentication (optional v2). |

### 4.4 Logout

| ID | Requirement |
|----|-------------|
| FR-13 | The system shall provide a logout endpoint that invalidates the current session. |
| FR-14 | On logout, the frontend shall clear all stored tokens and redirect to the login page. |

### 4.5 Protected Routes

| ID | Requirement |
|----|-------------|
| FR-15 | The frontend shall protect routes that require authentication. |
| FR-16 | Unauthenticated users attempting to access protected routes shall be redirected to the login page. |
| FR-17 | The backend shall reject API requests with missing or invalid JWTs with HTTP 401. |

---

## 5. Non-Functional Requirements

| ID | Category | Requirement |
|----|----------|-------------|
| NFR-01 | Performance | Authentication round-trip shall complete within 3 seconds under normal load. |
| NFR-02 | Security | All communication shall use HTTPS/TLS 1.2+. |
| NFR-03 | Security | JWT secrets shall be stored in environment variables, never hardcoded. |
| NFR-04 | Scalability | The backend shall support stateless JWT validation (no server-side session store required). |
| NFR-05 | Reliability | Google OAuth errors shall be caught and displayed as user-friendly messages. |
| NFR-06 | Maintainability | Code shall follow SOLID principles and be covered by unit tests. |
| NFR-07 | Compliance | User data from Google shall be handled in accordance with Google's API Terms of Service. |

---

## 6. System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        USER BROWSER                         │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                  React Frontend                      │   │
│  │   Login Page  →  Google Redirect  →  Dashboard      │   │
│  └──────────────────────┬───────────────────────────────┘   │
│                         │ HTTPS                             │
└─────────────────────────┼───────────────────────────────────┘
                          │
              ┌───────────▼───────────┐
              │   Spring Boot API     │
              │   (Port: 8080)        │
              │                       │
              │  /auth/google/login   │
              │  /auth/google/callback│
              │  /auth/logout         │
              │  /api/** (protected)  │
              └───────┬───────┬───────┘
                      │       │
          ┌───────────▼─┐   ┌─▼──────────────┐
          │  PostgreSQL  │   │  Google OAuth   │
          │  Database    │   │  APIs           │
          └─────────────┘   └────────────────┘
```

---

## 7. Technology Stack

### Backend

| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Spring Boot | 3.x |
| Language | Java | 17+ |
| Security | Spring Security + OAuth2 Resource Server | 6.x |
| JWT Library | jjwt (io.jsonwebtoken) | 0.12.x |
| Database ORM | Spring Data JPA + Hibernate | 3.x |
| Database | PostgreSQL | 15+ |
| Build Tool | Maven / Gradle | — |

### Frontend

| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | React | 18.x |
| Language | JavaScript / TypeScript | — |
| HTTP Client | Axios | 1.x |
| Routing | React Router DOM | 6.x |
| State Management | React Context / Redux Toolkit | — |
| Google Login SDK | @react-oauth/google | Latest |
| Styling | Tailwind CSS / Material UI | — |

---

## 8. Google OAuth2 Flow

### 8.1 Authorization Code Flow (Recommended)

```
User            React App        Spring Boot         Google
 │                 │                  │                  │
 │  Click Login    │                  │                  │
 │────────────────►│                  │                  │
 │                 │  Redirect to     │                  │
 │                 │  Google OAuth    │                  │
 │◄────────────────│                  │                  │
 │                 │                  │                  │
 │  Consent Screen │                  │                  │
 │────────────────────────────────────────────────────► │
 │                 │                  │                  │
 │  Authorization Code (redirect)     │                  │
 │◄──────────────────────────────────────────────────── │
 │                 │                  │                  │
 │  POST /auth/google/callback        │                  │
 │  { code: "..." }│                  │                  │
 │────────────────►│                  │                  │
 │                 │  Exchange Code   │                  │
 │                 │─────────────────►│                  │
 │                 │                  │  POST /token     │
 │                 │                  │─────────────────►│
 │                 │                  │  Google Tokens   │
 │                 │                  │◄─────────────────│
 │                 │                  │  Verify ID Token │
 │                 │                  │  Upsert User DB  │
 │                 │                  │  Issue App JWT   │
 │                 │  App JWT         │                  │
 │                 │◄─────────────────│                  │
 │  JWT stored     │                  │                  │
 │◄────────────────│                  │                  │
 │  Redirect to    │                  │                  │
 │  Dashboard      │                  │                  │
```

### 8.2 Google Cloud Console Setup

1. Go to [https://console.cloud.google.com](https://console.cloud.google.com)
2. Create a new project (or select an existing one)
3. Navigate to **APIs & Services → Credentials**
4. Click **Create Credentials → OAuth 2.0 Client IDs**
5. Application type: **Web application**
6. Add Authorized redirect URIs:
   - `http://localhost:8080/auth/google/callback` (development)
   - `https://yourdomain.com/auth/google/callback` (production)
7. Note the **Client ID** and **Client Secret**

---

## 9. Backend Design – Spring Boot

### 9.1 Project Dependencies (`pom.xml`)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-client</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

### 9.2 Application Configuration (`application.yml`)

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/appdb
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false

  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope:
              - openid
              - profile
              - email
            redirect-uri: "{baseUrl}/auth/google/callback"

app:
  jwt:
    secret: ${JWT_SECRET}
    expiration-ms: 3600000  # 1 hour
  cors:
    allowed-origins: "http://localhost:3000"
```

### 9.3 Package Structure

```
src/main/java/com/yourapp/
├── config/
│   ├── SecurityConfig.java
│   └── CorsConfig.java
├── controller/
│   └── AuthController.java
├── service/
│   ├── AuthService.java
│   ├── GoogleTokenVerifier.java
│   └── JwtService.java
├── repository/
│   └── UserRepository.java
├── entity/
│   └── User.java
├── dto/
│   ├── AuthResponse.java
│   └── GoogleCallbackRequest.java
└── filter/
    └── JwtAuthenticationFilter.java
```

### 9.4 Key Classes

#### `User.java` (Entity)

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String email;

    private String name;
    private String pictureUrl;
    private String googleSubjectId;  // Google's "sub" claim

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Getters and setters
}
```

#### `AuthController.java`

```java
@RestController
@RequestMapping("/auth")
public class AuthController {

    @GetMapping("/google/login")
    public ResponseEntity<?> googleLogin() {
        // Returns Google OAuth URL for frontend redirect
    }

    @PostMapping("/google/callback")
    public ResponseEntity<AuthResponse> googleCallback(
            @RequestBody GoogleCallbackRequest request) {
        // Exchanges code, verifies token, issues JWT
        return ResponseEntity.ok(authService.processGoogleCallback(request.getCode()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        // Clears cookie / token
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(user);
    }
}
```

#### `SecurityConfig.java`

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

### 9.5 JWT Service

```java
@Service
public class JwtService {

    public String generateToken(User user) {
        return Jwts.builder()
            .subject(user.getId())
            .claim("email", user.getEmail())
            .claim("name", user.getName())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(getSignKey())
            .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSignKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
```

---

## 10. Frontend Design – ReactJS

### 10.1 Project Setup

```bash
npx create-react-app my-app --template typescript
cd my-app
npm install @react-oauth/google axios react-router-dom
```

### 10.2 Project Structure

```
src/
├── api/
│   └── axiosClient.js       # Axios instance with interceptors
├── auth/
│   ├── AuthContext.jsx       # Global auth state
│   └── PrivateRoute.jsx      # Protected route wrapper
├── pages/
│   ├── LoginPage.jsx
│   └── DashboardPage.jsx
├── components/
│   └── GoogleLoginButton.jsx
└── App.jsx
```

### 10.3 Key Components

#### `App.jsx`

```jsx
import { GoogleOAuthProvider } from '@react-oauth/google';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import PrivateRoute from './auth/PrivateRoute';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';

function App() {
  return (
    <GoogleOAuthProvider clientId={process.env.REACT_APP_GOOGLE_CLIENT_ID}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/dashboard" element={
              <PrivateRoute>
                <DashboardPage />
              </PrivateRoute>
            } />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </GoogleOAuthProvider>
  );
}
```

#### `AuthContext.jsx`

```jsx
export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);

  const login = (userData, jwtToken) => {
    setUser(userData);
    setToken(jwtToken);
    // Store in memory or HttpOnly cookie (not localStorage)
  };

  const logout = async () => {
    await axios.post('/auth/logout');
    setUser(null);
    setToken(null);
    navigate('/login');
  };

  return (
    <AuthContext.Provider value={{ user, token, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
```

#### `GoogleLoginButton.jsx`

```jsx
import { useGoogleLogin } from '@react-oauth/google';
import axios from '../api/axiosClient';

function GoogleLoginButton() {
  const { login } = useContext(AuthContext);

  const handleGoogleLogin = useGoogleLogin({
    onSuccess: async (codeResponse) => {
      const response = await axios.post('/auth/google/callback', {
        code: codeResponse.code
      });
      login(response.data.user, response.data.token);
    },
    onError: (error) => console.error('Google login failed:', error),
    flow: 'auth-code'  // Uses authorization code flow
  });

  return (
    <button onClick={handleGoogleLogin} className="google-login-btn">
      Sign in with Google
    </button>
  );
}
```

#### `PrivateRoute.jsx`

```jsx
function PrivateRoute({ children }) {
  const { token } = useContext(AuthContext);
  return token ? children : <Navigate to="/login" replace />;
}
```

#### Axios Client with Interceptors

```javascript
const axiosClient = axios.create({
  baseURL: process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080',
  withCredentials: true  // For HttpOnly cookies
});

axiosClient.interceptors.request.use((config) => {
  const token = getTokenFromMemory(); // not localStorage
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

---

## 11. API Specifications

### `GET /auth/google/login`

Returns the Google OAuth2 authorization URL.

**Response:**
```json
{
  "authorizationUrl": "https://accounts.google.com/o/oauth2/auth?..."
}
```

---

### `POST /auth/google/callback`

Exchanges the authorization code for Google tokens, verifies them, and issues a JWT.

**Request Body:**
```json
{
  "code": "4/0AX4XfWi..."
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "uuid-here",
    "email": "user@gmail.com",
    "name": "John Doe",
    "pictureUrl": "https://lh3.googleusercontent.com/..."
  }
}
```

**Response (401 Unauthorized):**
```json
{
  "error": "Invalid or expired Google authorization code"
}
```

---

### `POST /auth/logout`

Invalidates the current session / clears cookie.

**Response (200 OK):**
```json
{ "message": "Logged out successfully" }
```

---

### `GET /auth/me`

Returns the currently authenticated user's profile.

**Headers:** `Authorization: Bearer <token>`

**Response (200 OK):**
```json
{
  "id": "uuid-here",
  "email": "user@gmail.com",
  "name": "John Doe",
  "pictureUrl": "https://lh3.googleusercontent.com/..."
}
```

---

## 12. Database Design

### Table: `users`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PK, NOT NULL | Internal user ID |
| `email` | VARCHAR(255) | UNIQUE, NOT NULL | User email from Google |
| `name` | VARCHAR(255) | NOT NULL | Full name from Google |
| `picture_url` | TEXT | NULLABLE | Profile picture URL |
| `google_subject_id` | VARCHAR(255) | UNIQUE, NOT NULL | Google `sub` claim |
| `created_at` | TIMESTAMP | NOT NULL | Account creation time |
| `updated_at` | TIMESTAMP | NOT NULL | Last profile update |

### SQL Script

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    picture_url TEXT,
    google_subject_id VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_google_sub ON users(google_subject_id);
```

---

## 13. Security Requirements

| ID | Requirement |
|----|-------------|
| SEC-01 | Google Client Secret shall never be exposed to the frontend. |
| SEC-02 | The JWT secret key shall be at least 256 bits and stored in environment variables. |
| SEC-03 | All API endpoints except `/auth/**` shall require a valid JWT. |
| SEC-04 | CORS shall be configured to allow only trusted origins. |
| SEC-05 | The ID token received from Google shall be verified using Google's public keys. |
| SEC-06 | Tokens shall not be stored in `localStorage` to prevent XSS attacks. |
| SEC-07 | CSRF protection shall be implemented for cookie-based token delivery. |
| SEC-08 | Sensitive configuration values shall use environment variables or a secrets manager. |

---

## 14. Error Handling

| Scenario | HTTP Status | Frontend Behavior |
|----------|-------------|-------------------|
| Google returns an error | 400 | Show error toast: "Google login failed. Please try again." |
| Invalid/expired auth code | 401 | Show error toast: "Authentication failed." |
| JWT expired | 401 | Auto-redirect to login page |
| Network/server error | 500 | Show error toast: "Something went wrong. Please try later." |
| User denies consent | — | Redirect back to login page with no error |

---

## 15. Testing Requirements

### 15.1 Unit Tests (Backend)

- `JwtService`: Token generation and validation
- `GoogleTokenVerifier`: Token verification with mocked Google response
- `AuthService`: User upsert logic (new user vs. existing user)

### 15.2 Integration Tests (Backend)

- `POST /auth/google/callback` with a valid mock code returns JWT
- `POST /auth/google/callback` with invalid code returns 401
- Protected endpoint returns 401 without JWT
- Protected endpoint returns 200 with valid JWT

### 15.3 Frontend Tests

- `GoogleLoginButton` renders correctly
- Successful login stores token and redirects to dashboard
- `PrivateRoute` redirects unauthenticated users to `/login`
- Logout clears state and redirects to `/login`

### 15.4 E2E Tests (Optional)

- Full OAuth flow using mocked Google endpoint (e.g., Cypress)

---

## 16. Deployment Considerations

### Environment Variables Required

| Variable | Description |
|----------|-------------|
| `GOOGLE_CLIENT_ID` | Google OAuth Client ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth Client Secret |
| `JWT_SECRET` | Secret key for JWT signing (256+ bits) |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `REACT_APP_GOOGLE_CLIENT_ID` | Google Client ID exposed to React (public) |
| `REACT_APP_API_BASE_URL` | Backend API URL |

### Checklist Before Go-Live

- [ ] Add production domain to Google Cloud Console's Authorized Redirect URIs
- [ ] Set `HTTPS` on all services
- [ ] Rotate JWT secret from development value
- [ ] Enable PostgreSQL SSL
- [ ] Set up proper CORS origins (no wildcard `*`)
- [ ] Review Google API scopes to request minimal permissions

---

## 17. Glossary

| Term | Definition |
|------|------------|
| OAuth 2.0 | Open authorization protocol for granting third-party access |
| OpenID Connect (OIDC) | Identity layer on top of OAuth 2.0 for authentication |
| JWT | JSON Web Token — a compact, signed token for stateless auth |
| ID Token | A JWT issued by Google containing user identity claims |
| Authorization Code | A short-lived code exchanged for tokens at the backend |
| `sub` claim | Google's stable unique identifier for a user |
| PKCE | Proof Key for Code Exchange — optional security enhancement |
| CORS | Cross-Origin Resource Sharing — browser security policy |

---

*End of Document*
