package it.whodas.gateway.filter;

import it.whodas.gateway.client.KeycloakClient;
import it.whodas.gateway.client.TokenValidationResult;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class TokenValidationGlobalFilter implements GlobalFilter, Ordered {

    private static final String LEGACY_TOKEN_HEADER = "TOKEN";

    private static final Set<String> EXCLUDED_PATHS = Set.of(
            "/api/v1/auth/login",
            "/api/v1/auth/refresh",
            "/api/v1/auth/client-token",
            "/api/v1/auth/validate",
            "/actuator"
    );

    private final KeycloakClient keycloakClient;

    public TokenValidationGlobalFilter(KeycloakClient keycloakClient) {
        this.keycloakClient = keycloakClient;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        for (String excluded : EXCLUDED_PATHS) {
            if (path.equals(excluded) || path.startsWith(excluded + "/")) {
                return chain.filter(exchange);
            }
        }

        String token = extractToken(exchange);

        if (token == null) {
            return unauthorized(exchange.getResponse());
        }

        return keycloakClient.introspectToken(token)
                .flatMap(result -> {
                    if (!result.active()) {
                        return unauthorized(exchange.getResponse());
                    }
                    return chain.filter(exchange);
                });
    }

    private String extractToken(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();
        String authorization = headers.getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            String token = authorization.substring(7).trim();
            if (!token.isEmpty()) {
                return token;
            }
        }
        String legacy = headers.getFirst(LEGACY_TOKEN_HEADER);
        if (legacy != null && !legacy.isBlank()) {
            return legacy.trim();
        }
        return null;
    }

    private Mono<Void> unauthorized(ServerHttpResponse response) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = "{\"error\":\"Token non valido o mancante\"}".getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}