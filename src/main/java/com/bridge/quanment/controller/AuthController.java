package com.bridge.quanment.controller;

import com.bridge.quanment.model.dto.AuthResponse;
import com.bridge.quanment.model.dto.GoogleCallbackRequest;
import com.bridge.quanment.service.AuthService;
import com.bridge.quanment.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for authentication endpoints.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "OAuth2 endpoints")
public class AuthController {

    private final AuthService authService;
    private final JwtService  jwtService;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    @Value("${app.google.redirect-uri:http://localhost:8080/api/auth/google/callback}")
    private String redirectUri;

    /**
     * Gets Google authorization URL.
     */
    @GetMapping("/google/login")
    @Operation(summary = "Get OAuth URL")
    public ResponseEntity<Map<String, String>> googleLogin() {
        String authUrl = String.format("https://accounts.google.com/o/oauth2/v2/auth?client_id=%s&redirect_uri=%s&response_type=code&scope=openid%%20profile%%20email&access_type=offline&prompt=select_account",
                googleClientId, redirectUri);
        return ResponseEntity.ok(Map.of("authorizationUrl", authUrl));
    }

    /**
     * Handles Google callback as a POST request (typically from the React frontend).
     */
    @PostMapping("/google/callback")
    @Operation(summary = "Handle OAuth callback (POST)")
    public ResponseEntity<AuthResponse> googleCallback(@Valid @RequestBody GoogleCallbackRequest request) {
        return ResponseEntity.ok(authService.processGoogleCallback(request.getCode()));
    }

    /**
     * Handles Google callback as a GET request (to support direct browser redirects and debugging).
     */
    @GetMapping("/google/callback")
    @Operation(summary = "Handle OAuth callback (GET)")
    public ResponseEntity<AuthResponse> googleCallbackGet(@RequestParam("code") String code) {
        return ResponseEntity.ok(authService.processGoogleCallback(code));
    }

    /**
     * Logs out the user.
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    /**
     * Gets current user profile.
     */
    @GetMapping("/me")
    @Operation(summary = "User Profile")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            @AuthenticationPrincipal String userId,
            @RequestHeader("Authorization") String authHeader) {
        
        String token = authHeader.substring(7);
        var claims = jwtService.extractAllClaims(token);

        return ResponseEntity.ok(Map.of(
                "id", userId,
                "email", claims.get("email", String.class),
                "name", claims.get("name", String.class)
        ));
    }
}
