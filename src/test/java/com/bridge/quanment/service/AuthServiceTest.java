package com.bridge.quanment.service;

import com.bridge.quanment.exception.GoogleAuthException;
import com.bridge.quanment.model.dto.AuthResponse;
import com.bridge.quanment.model.entity.User;
import com.bridge.quanment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private GoogleTokenVerifier googleTokenVerifier;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private Map<String, Object> googleClaims;

    @BeforeEach
    void setUp() {
        googleClaims = Map.of(
                "sub",     "google-sub-123",
                "email",   "jane@gmail.com",
                "name",    "Jane Doe",
                "picture", "https://photo.jpg"
        );
    }

    @Test
    void processGoogleCallback_ShouldUpsertUserAndReturnToken() {
        when(googleTokenVerifier.getUserInfo("code")).thenReturn(googleClaims);
        when(userRepository.findByGoogleSubjectId(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        
        User user = User.builder().id("uuid").email("jane@gmail.com").build();
        when(userRepository.save(any())).thenReturn(user);
        when(jwtService.generateToken(any())).thenReturn("token");

        AuthResponse response = authService.processGoogleCallback("code");

        assertThat(response.getToken()).isEqualTo("token");
        verify(userRepository).save(any());
    }

    @Test
    void processGoogleCallback_ShouldHandleAuthFailure() {
        when(googleTokenVerifier.getUserInfo(any())).thenThrow(new GoogleAuthException("Failed"));

        assertThatThrownBy(() -> authService.processGoogleCallback("code"))
                .isInstanceOf(GoogleAuthException.class);
    }
}
