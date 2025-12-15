package com.api_gateway.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final RouteValidator routeValidator;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public AuthenticationFilter(RouteValidator routeValidator,
                                @Value("${services.auth.url}") String authServiceUrl) {
        super(Config.class);
        this.routeValidator = routeValidator;
        this.webClient = WebClient.builder()
                .baseUrl(authServiceUrl)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            log.debug("Processing request to: {}", path);

            // Skip authentication for open endpoints
            if (routeValidator.isOpenEndpoint(request)) {
                log.debug("Open endpoint, skipping authentication: {}", path);
                return chain.filter(exchange);
            }

            // Check for Authorization header
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null) {
                log.warn("Missing Authorization header for: {}", path);
                return onError(exchange, "Missing Authorization header", HttpStatus.UNAUTHORIZED);
            }
            if (!authHeader.startsWith("Bearer ")) {
                log.warn("Invalid Authorization header format for: {}", path);
                return onError(exchange, "Invalid Authorization header format", HttpStatus.UNAUTHORIZED);
            }

            // Call Auth Service to validate token
            return webClient.get()
                    .uri("/api/auth/validate")
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .retrieve()
                    .bodyToMono(String.class)
                    .flatMap(responseBody -> {
                        try {
                            JsonNode root = objectMapper.readTree(responseBody);
                            JsonNode data = root.get("data");
                            
                            if (data == null || !data.get("valid").asBoolean()) {
                                log.warn("Token validation failed for: {}", path);
                                return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
                            }

                            String username = data.get("username").asText();
                            String role = data.get("role").asText();
                            Long userId = data.get("userId").asLong();

                            log.debug("Authenticated user: {} with role: {}", username, role);

                            // Add user info to headers for downstream services
                            ServerHttpRequest modifiedRequest = request.mutate()
                                    .header("X-User-Id", String.valueOf(userId))
                                    .header("X-User-Name", username)
                                    .header("X-User-Roles", role)
                                    .build();

                            return chain.filter(exchange.mutate().request(modifiedRequest).build());

                        } catch (Exception e) {
                            log.error("Error parsing auth response: {}", e.getMessage());
                            return onError(exchange, "Error validating token", HttpStatus.UNAUTHORIZED);
                        }
                    })
                    .onErrorResume(e -> {
                        log.error("Auth service error: {}", e.getMessage());
                        return onError(exchange, "Authentication service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
                    });
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");
        
        String body = String.format("{\"success\":false,\"message\":\"%s\",\"data\":null}", message);
        
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}
