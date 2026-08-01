package com.realestate.erp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String name,
        String version,
        String timezone,
        Cors cors,
        Security security,
        Pagination pagination,
        Storage storage
) {

    public AppProperties {
        storage = storage == null ? new Storage("./storage") : storage;
    }

    public record Cors(
            List<String> allowedOrigins,
            List<String> allowedMethods,
            List<String> allowedHeaders,
            boolean allowCredentials,
            long maxAge
    ) {
        public Cors {
            allowedOrigins = allowedOrigins == null ? new ArrayList<>() : List.copyOf(allowedOrigins);
            allowedMethods = allowedMethods == null ? List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                    : List.copyOf(allowedMethods);
            allowedHeaders = allowedHeaders == null ? List.of("*") : List.copyOf(allowedHeaders);
        }
    }

    public record Security(Jwt jwt) {
        public record Jwt(
                String secret,
                long accessTokenExpirationMs,
                long refreshTokenExpirationMs,
                String issuer
        ) {
        }
    }

    public record Pagination(int defaultPage, int defaultSize, int maxSize) {
    }

    public record Storage(String localBasePath) {
    }
}
