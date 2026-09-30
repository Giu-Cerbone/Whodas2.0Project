package it.whodas.gateway.config;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.config.GlobalCorsProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Rende il gateway l'unico emittente di header CORS.
 *
 * Il problema: se sia il gateway (spring.cloud.gateway.globalcors) sia un servizio
 * downstream aggiungono "Access-Control-Allow-Origin", l'header arriva al browser
 * con piu' valori ("http://localhost:4200, http://localhost:4200") e il browser
 * blocca la richiesta con ERR_FAILED. Nessun servizio downstream deve piu'
 * usare @CrossOrigin.
 *
 * Questo filtro e' la rete di sicurezza: al momento del commit della risposta
 * rimuove QUALSIASI header CORS gia' presente (quello del gateway, quello di un
 * servizio downstream, o entrambi duplicati per qualche filtro/istanza non
 * aggiornata) e ne scrive esattamente uno coerente con la configurazione.
 */
@Component
public class CorsHeaderSanitizerFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorsHeaderSanitizerFilter.class);

    private static final List<String> CORS_RESPONSE_HEADERS = List.of(
            HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
            HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
            HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
            HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS,
            HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
            HttpHeaders.ACCESS_CONTROL_MAX_AGE,
            HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
            HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS);

    private final CorsConfiguration corsConfiguration;

    public CorsHeaderSanitizerFilter(GlobalCorsProperties globalCorsProperties) {
        this.corsConfiguration = resolveConfiguration(globalCorsProperties.getCorsConfigurations());
        if (this.corsConfiguration == null) {
            log.warn("Nessuna CORSConfiguration globale trovata: il filtro CORS non aggiungera' header");
        } else {
            log.info("CORS gateway normalizzato, origini consentite: {}", corsConfiguration.getAllowedOrigins());
        }
    }

    private static CorsConfiguration resolveConfiguration(Map<String, CorsConfiguration> configurations) {
        if (configurations == null || configurations.isEmpty()) {
            return null;
        }
        CorsConfiguration wildcard = configurations.get("/**");
        if (wildcard != null) {
            return wildcard;
        }
        return configurations.values().iterator().next();
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        HttpHeaders requestHeaders = exchange.getRequest().getHeaders();
        String origin = requestHeaders.getFirst(HttpHeaders.ORIGIN);
        if (origin == null) {
            return chain.filter(exchange);
        }

        boolean preflight = requestHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD) != null;
        HttpHeaders responseHeaders = exchange.getResponse().getHeaders();

        ServerHttpResponseDecorator decorator = new ServerHttpResponseDecorator(exchange.getResponse()) {
            @Override
            public void beforeCommit(Supplier<? extends Mono<Void>> action) {
                writeSingleValueCorsHeaders(getHeaders(), origin, preflight);
                super.beforeCommit(action);
            }
        };

        if (preflight) {
            // Il preflight viene di norma short-circuitato dal CorsWebFilter del
            // gateway: questa copia difensiva evita risposte 403/405 se non lo fosse.
            writeSingleValueCorsHeaders(responseHeaders, origin, true);
        }

        return chain.filter(exchange.mutate().response(decorator).build());
    }

    private void writeSingleValueCorsHeaders(HttpHeaders headers, String origin, boolean preflight) {
        CORS_RESPONSE_HEADERS.forEach(headers::remove);
        if (corsConfiguration == null) {
            return;
        }
        String allowedOrigin = corsConfiguration.checkOrigin(origin);
        if (allowedOrigin == null) {
            log.debug("Origine non consentita, nessun header CORS emesso: {}", origin);
            return;
        }
        headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin);
        headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
        if (preflight) {
            List<String> methods = corsConfiguration.getAllowedMethods();
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
                    methods == null || methods.isEmpty() ? "*" : String.join(",", methods));
            List<String> allowHeaders = corsConfiguration.getAllowedHeaders();
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
                    allowHeaders == null || allowHeaders.isEmpty() ? "*" : String.join(",", allowHeaders));
            Long maxAge = corsConfiguration.getMaxAge();
            headers.set(HttpHeaders.ACCESS_CONTROL_MAX_AGE, String.valueOf(maxAge == null ? 3600L : maxAge));
        } else {
            List<String> exposed = corsConfiguration.getExposedHeaders();
            if (exposed != null && !exposed.isEmpty()) {
                headers.set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, String.join(",", exposed));
            }
        }
    }
}
