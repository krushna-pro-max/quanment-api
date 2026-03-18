package com.bridge.quanment.service;

import com.bridge.quanment.model.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for JwtService.
 */
class JwtServiceTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString("test-secret-key-must-be-long-eno".getBytes());

    private static final long EXPIRATION_MS = 3600000L;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, EXPIRATION_MS);
    }

    @Test
    void generateToken_ShouldReturnValidToken() {
        User user = buildUser();
        String token = jwtService.generateToken(user);
        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUserId(token)).isEqualTo("user-001");
    }

    @Test
    void isTokenValid_ShouldValidateCorrectly() {
        String token = jwtService.generateToken(buildUser());
        assertThat(jwtService.isTokenValid(token)).isTrue();
        
        String tampered = token.substring(0, token.length() - 4) + "xxxx";
        assertThat(jwtService.isTokenValid(tampered)).isFalse();
    }

    private User buildUser() {
        return User.builder()
                .id("user-001")
                .email("test@gmail.com")
                .name("Test User")
                .googleSubjectId("google-sub-001")
                .build();
    }
}
