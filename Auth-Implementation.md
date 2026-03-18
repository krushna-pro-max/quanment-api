# Google Authentication Implementation Guide

This document outlines the architecture and implementation details of the Google Social Login and JWT-based authorization system in the Quanment project.

---

## 🏗️ Architecture Overview

The authentication system is designed to be **stateless**, using **JWT (JSON Web Tokens)** for session management and **Google OAuth2** for cross-platform identity verification.

1.  **OAuth2 Authorization Code Flow**: The backend manages the server-to-server exchange of codes for access tokens, keeping the Client Secret hidden from the browser.
2.  **Stateless Security**: No server-side session state is stored. Every request is verified via a `Bearer` token in the `Authorization` header.
3.  **User Provisioning (UPSERT)**: New users are automatically created on their first login. Existing users have their profile information (name, picture) synchronized on every subsequent login.

---

## 🛣️ Authentication Flow

### 1. Initiation (`GET /auth/google/login`)
The backend provides the correct Google Consent Screen URL, ensuring the `client_id` and `redirect_uri` match your Google Cloud Console configuration.

### 2. Redirection & Consent
The user is redirected to Google. Upon successful login, Google redirects back with a one-time `code` parameter.

### 3. Verification & JWT Issuance (`POST/GET /auth/google/callback`)
-   **Exchange**: The backend sends the code to Google's token endpoint to receive an `access_token`.
-   **Profile Fetch**: The backend uses the access token to fetch the user's Google ID (`sub`), email, and profile name.
-   **UPSERT**: The user is created or updated in the H2 database.
-   **JWT Signing**: The backend signs a new JWT (valid for 1 hour by default) using the `HS256` algorithm and the `JWT_SECRET`.
-   **Response**: The JWT is returned to the client.

---

## 🛡️ Security Configuration

### `JwtAuthenticationFilter`
A custom `OncePerRequestFilter` that intercepts all incoming API requests:
1.  Extracts the token from the `Authorization: Bearer <token>` header.
2.  Validates the signature and expiration using `JwtService`.
3.  Populates the `SecurityContext` with a standard `UsernamePasswordAuthenticationToken` if valid.

### `SecurityConfig`
Stateless policy using Spring Security:
-   **Public Path**: `/api/auth/google/**`, `/api/actuator/health`, and documentation endpoints.
-   **Private Path**: `/api/measurements/**`, `/api/auth/me`, and `/api/auth/logout`.

---

## ⚙️ Configuration (Environment Variables)

The system is configured via a **`.env`** file at the project root:

| Key | Description |
| :--- | :--- |
| `GOOGLE_CLIENT_ID` | OAuth2 Client ID from Google Cloud Console. |
| `GOOGLE_CLIENT_SECRET` | OAuth2 Client Secret from Google Cloud Console. |
| `GOOGLE_REDIRECT_URI` | The URL Google redirects back to (must match Google Console). |
| `JWT_SECRET` | A 32-byte Base64-encoded string for signing tokens. |
| `JWT_EXPIRATION_MS` | Token lifespan in milliseconds (default: 3,600,000). |

---

## 🚀 How to Test (Manual Flow)

1.  **Start Application**: Run `.\mvnw.cmd spring-boot:run`.
2.  **Get Login URL**: Navigate to `http://localhost:8080/api/auth/google/login`.
3.  **Perform Login**: Navigate to the `authorizationUrl` returned in the JSON.
4.  **Capture Token**: After consent, you will be redirected to the callback URL. Copy the resulting `token` from the response.
5.  **Use Token**: Add the token to the `Authorization` header in Postman or `curl`:
    `Authorization: Bearer YOUR_JWT_TOKEN`

---

## 📜 Key Implementation Files
-   **`SecurityConfig.java`**: Main security policy and filter chain definition.
-   **`JwtService.java`**: Token signing, claim extraction, and validation.
-   **`GoogleTokenVerifier.java`**: Server-side communication with Google OAuth2 APIs.
-   **`AuthService.java`**: Business logic for user creation/updates.
-   **`JwtAuthenticationFilter.java`**: The "guard" that secures every single request.
-   **`AuthController.java`**: REST endpoints for the login flow.
