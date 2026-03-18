package com.bridge.quanment.service;

import com.bridge.quanment.exception.GoogleAuthException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Service to verify Google OAuth2 tokens and fetch user information.
 */
@Service
@Slf4j
public class GoogleTokenVerifier {

    private static final String TOKEN_URL    = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final RestTemplate restTemplate;

    public GoogleTokenVerifier(
            @Value("${spring.security.oauth2.client.registration.google.client-id}") String clientId,
            @Value("${spring.security.oauth2.client.registration.google.client-secret}") String clientSecret,
            @Value("${app.google.redirect-uri:http://localhost:8080/api/auth/google/callback}") String redirectUri) {
        this.clientId     = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri  = redirectUri;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Exchanges auth code for user info from Google.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getUserInfo(String authorizationCode) {
        String accessToken = exchangeCodeForAccessToken(authorizationCode);
        return fetchUserInfo(accessToken);
    }

    @SuppressWarnings("unchecked")
    private String exchangeCodeForAccessToken(String code) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code",          code);
        params.add("client_id",     clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri",  redirectUri);
        params.add("grant_type",    "authorization_code");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    TOKEN_URL,
                    new HttpEntity<>(params, headers),
                    Map.class
            );

            Map<String, Object> body = response.getBody();
            if (body == null || !body.containsKey("access_token")) {
                throw new GoogleAuthException("Failed to obtain access token from Google");
            }
            return (String) body.get("access_token");
        } catch (RestClientException ex) {
            throw new GoogleAuthException("Network error with Google: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchUserInfo(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    USERINFO_URL,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );

            Map<String, Object> userInfo = response.getBody();
            if (userInfo == null || !userInfo.containsKey("sub")) {
                throw new GoogleAuthException("Invalid user info from Google");
            }
            return userInfo;
        } catch (RestClientException ex) {
            throw new GoogleAuthException("Network error fetching Google info: " + ex.getMessage());
        }
    }
}
