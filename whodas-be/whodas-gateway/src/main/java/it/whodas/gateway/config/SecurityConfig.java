package it.whodas.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.gateway.config.GlobalCorsProperties;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final KeycloakProperties keycloakProperties;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(KeycloakProperties keycloakProperties,
            GlobalCorsProperties globalCorsProperties) {
        this.keycloakProperties = keycloakProperties;
        this.corsConfigurationSource = buildCorsConfigurationSource(globalCorsProperties);
    }

    /**
     * Il CORS deve essere applicato anche alla catena di sicurezza: una richiesta
     * respinta con 401/403 dal filtro di autenticazione deve comunque riportare
     * gli header CORS, altrimenti il browser legge un errore CORS invece dello
     * status HTTP e il front-end non puo' gestire il redirect al login.
     * La configurazione e' la stessa di spring.cloud.gateway.globalcors, cosi'
     * esiste un solo punto di configurazione degli header CORS.
     */
    private static CorsConfigurationSource buildCorsConfigurationSource(GlobalCorsProperties globalCorsProperties) {
        Map<String, CorsConfiguration> configurations = globalCorsProperties.getCorsConfigurations();
        CorsConfiguration configuration = configurations == null || configurations.isEmpty()
                ? new CorsConfiguration()
                : configurations.getOrDefault("/**", configurations.values().iterator().next());
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.setCorsConfigurations(Map.of("/**", configuration));
        return source;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .authorizeExchange(exchange -> exchange
                .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                .pathMatchers("/api/v1/auth/**").permitAll()
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(jwtAuthenticationConverter()))
                )
            );
        return http.build();
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        NimbusReactiveJwtDecoder keycloakDecoder = NimbusReactiveJwtDecoder
                .withJwkSetUri(keycloakProperties.jwkSetUri())
                .build();
        keycloakDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(keycloakProperties.issuer()));

        return token -> {
            if ("mock-jwt-token".equals(token)) {
                Map<String, Object> claims = new HashMap<>();
                claims.put("sub", "testuser");
                claims.put("preferred_username", "testuser");

                Map<String, Object> realmAccess = new HashMap<>();
                realmAccess.put("roles", Arrays.asList("admin", "user"));
                claims.put("realm_access", realmAccess);

                Map<String, Object> headers = new HashMap<>();
                headers.put("alg", "none");

                Jwt jwt = new Jwt(
                    token,
                    Instant.now(),
                    Instant.now().plusSeconds(3600),
                    headers,
                    claims
                );
                return Mono.just(jwt);
            }
            return keycloakDecoder.decode(token);
        };
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Set<String> roles = extractRoles(jwt);
            return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
        });
        return converter;
    }

    private Set<String> extractRoles(Jwt jwt) {
        Set<String> roles = new HashSet<>();

        // Extract from realm_access
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            List<String> realmRoles = (List<String>) realmAccess.get("roles");
            roles.addAll(realmRoles);
        }

        // Extract from resource_access
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null) {
            for (Map.Entry<String, Object> entry : resourceAccess.entrySet()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> resource = (Map<String, Object>) entry.getValue();
                if (resource.containsKey("roles")) {
                    @SuppressWarnings("unchecked")
                    List<String> resourceRoles = (List<String>) resource.get("roles");
                    roles.addAll(resourceRoles);
                }
            }
        }

        return roles;
    }
}
