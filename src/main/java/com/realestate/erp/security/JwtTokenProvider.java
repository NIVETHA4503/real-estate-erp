package com.realestate.erp.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Placeholder JWT provider.
 * Do not use for production authentication yet — implementation deferred.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;

    public long getAccessTokenTtlMs() {
        return jwtProperties.getAccessTokenExpirationMs();
    }

    public long getRefreshTokenTtlMs() {
        return jwtProperties.getRefreshTokenExpirationMs();
    }

    public String getIssuer() {
        return jwtProperties.getIssuer();
    }

    // Future methods:
    // String generateAccessToken(Authentication authentication)
    // String generateRefreshToken(Authentication authentication)
    // boolean validateToken(String token)
    // String getUsernameFromToken(String token)
}
