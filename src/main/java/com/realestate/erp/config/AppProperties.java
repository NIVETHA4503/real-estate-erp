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
        security = security == null
                ? new Security(
                        new Security.Jwt(
                                "change-me-in-production-use-at-least-256-bit-secret-key",
                                900_000L,
                                604_800_000L,
                                "real-estate-erp",
                                "real-estate-erp-api"),
                        new Security.RateLimit(20, 60_000L))
                : security;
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

    public record Security(Jwt jwt, RateLimit rateLimit) {
        public Security {
            rateLimit = rateLimit == null ? new RateLimit(20, 60_000L) : rateLimit;
        }

        public record Jwt(
                String secret,
                long accessTokenExpirationMs,
                long refreshTokenExpirationMs,
                String issuer,
                String audience
        ) {
            public Jwt {
                audience = audience == null || audience.isBlank() ? issuer : audience;
            }
        }

        public record RateLimit(int requests, long windowMs) {
        }
    }

    public record Pagination(int defaultPage, int defaultSize, int maxSize) {
    }

    public record Storage(String localBasePath) {
    }
}
