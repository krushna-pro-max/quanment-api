package com.bridge.quanment.service;

import com.bridge.quanment.exception.GoogleAuthException;
import com.bridge.quanment.model.dto.AuthResponse;
import com.bridge.quanment.model.dto.UserResponse;
import com.bridge.quanment.model.entity.User;
import com.bridge.quanment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

/**
 * Service for managing user authentication and profile synchronization.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final UserRepository       userRepository;
    private final JwtService           jwtService;

    /**
     * Processes Google OAuth2 callback, upserts user, and generates JWT.
     */
    @Transactional
    public AuthResponse processGoogleCallback(String authorizationCode) {
        Map<String, Object> googleClaims = googleTokenVerifier.getUserInfo(authorizationCode);

        String googleSubjectId = extractRequiredClaim(googleClaims, "sub");
        String email           = extractRequiredClaim(googleClaims, "email");
        String name            = (String) googleClaims.getOrDefault("name", email);
        String pictureUrl      = (String) googleClaims.get("picture");

        User user = upsertUser(googleSubjectId, email, name, pictureUrl);
        String jwt = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(jwt)
                .user(toUserResponse(user))
                .build();
    }

    private User upsertUser(String googleSubjectId, String email, String name, String pictureUrl) {
        Optional<User> existing = userRepository.findByGoogleSubjectId(googleSubjectId);

        if (existing.isEmpty()) {
            existing = userRepository.findByEmail(email);
        }

        if (existing.isPresent()) {
            User user = existing.get();
            user.setName(name);
            user.setPictureUrl(pictureUrl);
            user.setGoogleSubjectId(googleSubjectId);
            return userRepository.save(user);
        }

        User newUser = User.builder()
                .email(email)
                .name(name)
                .pictureUrl(pictureUrl)
                .googleSubjectId(googleSubjectId)
                .build();
        return userRepository.save(newUser);
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .pictureUrl(user.getPictureUrl())
                .build();
    }

    private String extractRequiredClaim(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new GoogleAuthException("Missing Google claim: " + key);
        }
        return value.toString();
    }
}
