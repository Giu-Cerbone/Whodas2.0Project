package it.whodas.gateway.controller;

import it.whodas.gateway.client.KeycloakClient;
import it.whodas.gateway.client.TokenResponse;
import it.whodas.gateway.dto.LoginRequest;
import it.whodas.gateway.dto.RefreshRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final KeycloakClient keycloakClient;

    public AuthController(KeycloakClient keycloakClient) {
        this.keycloakClient = keycloakClient;
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<Map<String, Object>>> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null
                || request.getUsername().isBlank() || request.getPassword().isBlank()) {
            return Mono.just(error("Username e password sono obbligatori"));
        }

        return keycloakClient.requestAccessToken(request.getUsername(), request.getPassword())
                .map(token -> {
                    if (!token.isValid()) {
                        String errorMsg = token.errorDescription() != null ? token.errorDescription() : "Credenziali non valide ClientID e Client Secret";
                        return ResponseEntity.status(401).body(errorBody(errorMsg));
                    }
                    return ResponseEntity.ok(successBody("Login successful", token));
                })
                .defaultIfEmpty(ResponseEntity.status(401).body(errorBody("Credenziali non valide ClientID e Client Secret -- ")));
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<Map<String, Object>>> refresh(@RequestBody RefreshRequest request) {
        if (request.getRefreshToken() == null || request.getRefreshToken().isBlank()) {
            return Mono.just(error("refreshToken mancante"));
        }

        return keycloakClient.refreshAccessToken(request.getRefreshToken())
                .map(token -> {
                    if (!token.isValid()) {
                        return ResponseEntity.status(401).body(errorBody("Refresh token non valido"));
                    }
                    return ResponseEntity.ok(successBody("Token refreshed", token));
                })
                .defaultIfEmpty(ResponseEntity.status(401).body(errorBody("Refresh token non valido")));
    }

    @PostMapping("/client-token")
    public Mono<ResponseEntity<Map<String, Object>>> clientToken() {
        return keycloakClient.requestClientCredentialsToken()
                .map(token -> {
                    if (!token.isValid()) {
                        String errorMsg = token.errorDescription() != null ? token.errorDescription() : "Client credentials non validi";
                        return ResponseEntity.status(401).body(errorBody(errorMsg));
                    }
                    return ResponseEntity.ok(successBody("Client token obtained", token));
                })
                .defaultIfEmpty(ResponseEntity.status(401).body(errorBody("Client credentials non validi")));
    }

    @PostMapping("/validate")
    public Mono<ResponseEntity<Map<String, Object>>> validateToken(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestHeader(name = "TOKEN", required = false) String legacyToken) {
        String token = extractToken(authorization, legacyToken);
        if (token == null) {
            return Mono.just(ResponseEntity.status(401).body(errorBody("Token mancante")));
        }

        return keycloakClient.introspectToken(token)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (!result.active()) {
                        response.put("valid", false);
                        response.put("message", "Token non valido o scaduto");
                        return ResponseEntity.status(401).body(response);
                    }
                    response.put("valid", true);
                    response.put("message", "Token valido");
                    response.put("username", result.username());
                    response.put("sub", result.sub());
                    response.put("exp", result.exp());
                    return ResponseEntity.ok(response);
                });
    }

    private ResponseEntity<Map<String, Object>> error(String message) {
        return ResponseEntity.badRequest().body(errorBody(message));
    }

    private String extractToken(String authorization, String legacyToken) {
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            String token = authorization.substring(7).trim();
            if (!token.isEmpty()) {
                return token;
            }
        }
        if (authorization != null && !authorization.isBlank() && !authorization.contains(" ")) {
            return authorization.trim();
        }
        if (legacyToken != null && !legacyToken.isBlank()) {
            return legacyToken.trim();
        }
        return null;
    }

    private Map<String, Object> successBody(String message, TokenResponse token) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("token", token.accessToken());
        response.put("refreshToken", token.refreshToken());
        response.put("tokenType", token.tokenType());
        response.put("expiresIn", token.expiresIn());
        return response;
    }

    private Map<String, Object> errorBody(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}