package com.bridge.quanment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test — verifies that the full Spring application context loads correctly.
 *
 * <p>Test-safe property overrides are supplied inline so the test never requires
 * real environment variables (GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, JWT_SECRET)
 * to be present on the CI/CD runner or the developer's machine.
 *
 * <p>The JWT secret is a valid Base64-encoded 32-byte (256-bit) value so that
 * {@code JwtService} initialises without throwing an {@code InvalidKeyException}.
 */
@SpringBootTest(properties = {
        // Fake Google OAuth2 credentials — context needs them to bind
        "spring.security.oauth2.client.registration.google.client-id=test-client-id",
        "spring.security.oauth2.client.registration.google.client-secret=test-client-secret",
        // Valid Base64-encoded 32-byte JWT secret for test use
        "app.jwt.secret=dGVzdC1zZWNyZXQta2V5LW11c3QtYmUtbG9uZy1lbm91Z2g=",
        "app.jwt.expiration-ms=3600000",
        // Suppress Google redirect URI resolution issues in test
        "app.google.redirect-uri=http://localhost:8080/api/auth/google/callback",
        "app.cors.allowed-origins=http://localhost:3000"
})
class QuanmentApplicationTests {

    @Test
    void contextLoads() {
        // If the application context starts without error, this test passes.
    }
}
