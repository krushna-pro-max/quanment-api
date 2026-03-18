# Google Login – Mermaid Diagrams

---

## 1. Sequence Diagram – OAuth2 Authorization Code Flow

```mermaid
sequenceDiagram
    actor User
    participant React as React Frontend
    participant Spring as Spring Boot Backend
    participant Google as Google OAuth2

    User->>React: Click "Sign in with Google"
    React->>Google: Redirect to OAuth2 Consent Screen
    Google-->>User: Display Consent Screen
    User->>Google: Grant Permission
    Google-->>React: Redirect with Authorization Code

    React->>Spring: POST /auth/google/callback { code }
    Spring->>Google: Exchange Code for Tokens
    Google-->>Spring: ID Token + Access Token
    Spring->>Spring: Verify ID Token (signature & claims)
    Spring->>Spring: Upsert User in Database
    Spring->>Spring: Generate App JWT
    Spring-->>React: Return JWT + User Profile

    React->>React: Store JWT (memory / HttpOnly cookie)
    React-->>User: Redirect to Dashboard
```

---

## 2. Flowchart – Backend Authentication Logic

```mermaid
flowchart TD
    A([Start: Receive Auth Code]) --> B[Exchange Code with Google]
    B --> C{Exchange Successful?}
    C -- No --> D[Return 401 Unauthorized]
    C -- Yes --> E[Verify ID Token Signature]
    E --> F{Token Valid?}
    F -- No --> D
    F -- Yes --> G[Extract Claims: email, name, sub, picture]
    G --> H{User exists in DB?}
    H -- No --> I[Create New User Record]
    H -- Yes --> J[Update User Profile]
    I --> K[Generate App JWT]
    J --> K
    K --> L[Return JWT + User Info]
    L --> M([End: Auth Success])
```

---

## 3. Flowchart – Frontend Login Flow

```mermaid
flowchart TD
    A([User Opens App]) --> B{Has Valid JWT?}
    B -- Yes --> C[Load Dashboard]
    B -- No --> D[Show Login Page]
    D --> E[User Clicks Sign in with Google]
    E --> F[Redirect to Google Consent]
    F --> G{User Grants Permission?}
    G -- No --> H[Redirect back to Login Page]
    G -- Yes --> I[Receive Auth Code]
    I --> J[POST /auth/google/callback]
    J --> K{Backend Returns JWT?}
    K -- No --> L[Show Error Toast]
    L --> D
    K -- Yes --> M[Store JWT in Memory]
    M --> N[Set Auth Context]
    N --> C
```

---

## 4. Component Diagram – System Architecture

```mermaid
graph TB
    subgraph Browser["🌐 Browser"]
        React["React App"]
        Context["AuthContext"]
        Router["React Router"]
        Axios["Axios Client"]
    end

    subgraph Backend["☕ Spring Boot"]
        Controller["AuthController"]
        Security["SecurityConfig"]
        JwtService["JwtService"]
        AuthService["AuthService"]
        Filter["JwtAuthFilter"]
    end

    subgraph Database["🗄️ PostgreSQL"]
        UsersTable["users table"]
    end

    subgraph Google["🔵 Google Cloud"]
        OAuth["OAuth2 API"]
        TokenAPI["Token Endpoint"]
        JWKS["JWKS Endpoint"]
    end

    React --> Context
    React --> Router
    React --> Axios
    Axios -->|HTTPS| Controller
    Controller --> AuthService
    AuthService --> JwtService
    AuthService -->|Upsert| UsersTable
    AuthService -->|Exchange Code| TokenAPI
    JwtService -->|Verify Keys| JWKS
    Security --> Filter
    Filter --> JwtService
    React -->|Redirect| OAuth
```

---

## 5. Entity Relationship Diagram – Database

```mermaid
erDiagram
    USERS {
        UUID id PK
        VARCHAR email UK
        VARCHAR name
        TEXT picture_url
        VARCHAR google_subject_id UK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    SESSIONS {
        UUID id PK
        UUID user_id FK
        TEXT jwt_token
        TIMESTAMP issued_at
        TIMESTAMP expires_at
        BOOLEAN is_revoked
    }

    USERS ||--o{ SESSIONS : "has"
```

---

## 6. State Diagram – User Auth State

```mermaid
stateDiagram-v2
    [*] --> Unauthenticated : App Loads

    Unauthenticated --> Authenticating : Click Sign in with Google
    Authenticating --> Unauthenticated : Google Denied / Error
    Authenticating --> Authenticated : JWT Received

    Authenticated --> Unauthenticated : Logout
    Authenticated --> Authenticated : Token Refresh
    Authenticated --> TokenExpired : JWT Expired

    TokenExpired --> Unauthenticated : Redirect to Login
    TokenExpired --> Authenticated : Silent Refresh (v2)
```

---

## 7. Class Diagram – Backend Core Classes

```mermaid
classDiagram
    class User {
        +String id
        +String email
        +String name
        +String pictureUrl
        +String googleSubjectId
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class AuthController {
        +googleLogin() ResponseEntity
        +googleCallback(code) ResponseEntity
        +logout() ResponseEntity
        +getCurrentUser() ResponseEntity
    }

    class AuthService {
        -UserRepository userRepo
        -JwtService jwtService
        -GoogleTokenVerifier verifier
        +processGoogleCallback(code) AuthResponse
        +upsertUser(googleClaims) User
    }

    class JwtService {
        -String secret
        -long expirationMs
        +generateToken(user) String
        +extractAllClaims(token) Claims
        +isTokenValid(token) boolean
    }

    class GoogleTokenVerifier {
        +verifyIdToken(idToken) GoogleIdToken
        +exchangeCodeForTokens(code) TokenResponse
    }

    class UserRepository {
        +findByEmail(email) Optional~User~
        +findByGoogleSubjectId(sub) Optional~User~
        +save(user) User
    }

    AuthController --> AuthService
    AuthService --> JwtService
    AuthService --> GoogleTokenVerifier
    AuthService --> UserRepository
    UserRepository --> User
```

