package com.realestate.erp.security;

import com.realestate.erp.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Typed accessor for JWT settings.
 * Token issuance / validation will be implemented in the authentication module.
 */
@Component
@RequiredArgsConstructor
public class JwtProperties {

    private final AppProperties appProperties;

    public String getSecret() {
        return appProperties.security().jwt().secret();
    }

    public long getAccessTokenExpirationMs() {
        return appProperties.security().jwt().accessTokenExpirationMs();
    }

    public long getRefreshTokenExpirationMs() {
        return appProperties.security().jwt().refreshTokenExpirationMs();
    }

    public String getIssuer() {
        return appProperties.security().jwt().issuer();
    }
}
