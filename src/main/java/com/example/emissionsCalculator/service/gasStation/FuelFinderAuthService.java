package com.example.emissionsCalculator.service.gasStation;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Instant;

/**
 * <b>What it is:</b> OAuth2 Client Credentials authentication service for GOV.UK Fuel Finder.
 * <b>What it is for:</b> Obtaining and caching valid Bearer tokens for requests to the official British government API.
 * <b>Where it came from:</b> GOV.UK Fuel Finder Service OAuth2 server (`/oauth/token`).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FuelFinderAuthService {

    /** Spring Boot 3 RestClient for HTTP calls. */
    private final RestClient restClient = RestClient.create();

    /** OAuth2 server URL injected from application.properties. */
    @Value("${fuelfinder.api.auth-url}")
    private String authUrl;

    /** Client ID official. */
    @Value("${fuelfinder.api.client-id}")
    private String clientId;

    /** Client Secret official. */
    @Value("${fuelfinder.api.client-secret}")
    private String clientSecret;

    /** Scope of the permissions. */
    @Value("${fuelfinder.api.scope:fuelfinder.read}")
    private String scope;

    /** Token stored in memory. */
    private String cachedToken;

    /** Expiry timestamp of the active token. */
    private Instant tokenExpiration;

    /**
     * <b>What it is:</b> Access token retrieval.
     * <b>What it is for:</b> Returns the cached token if valid, or makes a new OAuth2 request.
     * <b>Where it came from:</b> Internal authentication business rule.
     *
     * @return String contendo o Bearer Access Token.
     */
    public String getAccessToken() {
        if (cachedToken != null && tokenExpiration != null && Instant.now().isBefore(tokenExpiration.minusSeconds(60))) {
            return cachedToken;
        }

        log.info("🔑 A solicitar Token of Acesso OAuth2 to the Fuel Finder...");

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("scope", scope);

        try {
            TokenResponse response = restClient.post()
                    .uri(authUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .body(TokenResponse.class);

            if (response != null && response.getAccessToken() != null) {
                this.cachedToken = response.getAccessToken();
                long expiresIn = response.getExpiresIn();
                this.tokenExpiration = Instant.now().plusSeconds(expiresIn);

                log.info("✅ Token obtained successfully (expires in {}s).", expiresIn);
                return this.cachedToken;
            }
            throw new RuntimeException("Null or invalid OAuth2 response.");

        } catch (HttpClientErrorException e) {
            log.error("❌ Error of the API ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failure OAuth2: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("❌ Failure of ligação OAuth2: {}", e.getMessage());
            throw new RuntimeException("Error to the conectar to the servidor OAuth2: " + e.getMessage(), e);
        }
    }

    /** DTO interno of response of Token. */
    @Data
    private static class TokenResponse {
        @JsonProperty("access_token")
        private String accessToken;

        @JsonProperty("expires_in")
        private long expiresIn;

        @JsonProperty("token_type")
        private String tokenType;
    }
}