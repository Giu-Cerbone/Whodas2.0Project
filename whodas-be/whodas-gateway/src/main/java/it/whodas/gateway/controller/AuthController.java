package it.whodas.gateway.controller;

import it.whodas.gateway.client.KeycloakClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
                        String errorMsg = token.errorDescription() != null ? token.errorDescription() : "Credenziali non valide";
                        return ResponseEntity.status(401).body(errorBody(errorMsg));
                    }
                    return ResponseEntity.ok(successBody("Login successful", token));
                })
                .defaultIfEmpty(ResponseEntity.status(401).body(errorBody("Credenziali non valide")));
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
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> response = new HashMap<>();

        if (token != null && token.startsWith("Bearer ") && token.length() > "Bearer ".length()) {
            response.put("valid", true);
            response.put("message", "Token is valid");
            return ResponseEntity.ok(response);
        }

        response.put("valid", false);
        response.put("message", "Invalid token");
        return ResponseEntity.status(401).body(response);
    }

    private ResponseEntity<Map<String, Object>> error(String message) {
        return ResponseEntity.badRequest().body(errorBody(message));
    }

    private Map<String, Object> successBody(String message, KeycloakClient.TokenResponse token) {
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

class LoginRequest {
    private String username;
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

class RefreshRequest {
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}