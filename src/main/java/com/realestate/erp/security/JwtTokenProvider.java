package com.realestate.erp.security;

import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.exception.BusinessException;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Issues and validates JWT access / refresh tokens.
 */
@Component
public class JwtTokenProvider {

    public static final String CLAIM_TOKEN_TYPE = "typ";
    public static final String CLAIM_USER_PUBLIC_ID = "uid";
    public static final String CLAIM_COMPANY_PUBLIC_ID = "cid";
    public static final String CLAIM_COMPANY_CODE = "ccode";
    public static final String CLAIM_AUTHORITIES = "auth";
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    private final JwtProperties jwtProperties;
    private SecretKey secretKey;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @PostConstruct
    void initSigningKey() {
        this.secretKey = resolveSigningKey(jwtProperties.getSecret());
    }

    public String generateAccessToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(jwtProperties.getAccessTokenExpirationMs());
        List<String> authorities = user.getAuthorities().stream().map(Object::toString).toList();

        return Jwts.builder()
                .issuer(jwtProperties.getIssuer())
                .audience().add(jwtProperties.getAudience()).and()
                .subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .notBefore(Date.from(now.minusSeconds(5)))
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ACCESS)
                .claim(CLAIM_USER_PUBLIC_ID, user.getUserPublicId().toString())
                .claim(CLAIM_COMPANY_PUBLIC_ID, user.getCompanyPublicId().toString())
                .claim(CLAIM_COMPANY_CODE, user.getCompanyCode())
                .claim(CLAIM_AUTHORITIES, authorities)
                .signWith(secretKey)
                .compact();
    }

    public String generateRefreshToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(jwtProperties.getRefreshTokenExpirationMs());

        return Jwts.builder()
                .issuer(jwtProperties.getIssuer())
                .audience().add(jwtProperties.getAudience()).and()
                .subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .notBefore(Date.from(now.minusSeconds(5)))
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH)
                .claim(CLAIM_USER_PUBLIC_ID, user.getUserPublicId().toString())
                .claim(CLAIM_COMPANY_PUBLIC_ID, user.getCompanyPublicId().toString())
                .signWith(secretKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(jwtProperties.getIssuer())
                    .requireAudience(jwtProperties.getAudience())
                    .clockSkewSeconds(30)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new BusinessException(ErrorCode.EXPIRED_TOKEN, ErrorCode.EXPIRED_TOKEN.getDefaultMessage());
        } catch (SecurityException | MalformedJwtException | UnsupportedJwtException | IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, ErrorCode.INVALID_TOKEN.getDefaultMessage());
        }
    }

    public boolean isAccessToken(Claims claims) {
        return TOKEN_TYPE_ACCESS.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    public boolean isRefreshToken(Claims claims) {
        return TOKEN_TYPE_REFRESH.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    public UUID getUserPublicId(Claims claims) {
        return UUID.fromString(claims.get(CLAIM_USER_PUBLIC_ID, String.class));
    }

    public UUID getCompanyPublicId(Claims claims) {
        return UUID.fromString(claims.get(CLAIM_COMPANY_PUBLIC_ID, String.class));
    }

    public long getAccessTokenExpirationMs() {
        return jwtProperties.getAccessTokenExpirationMs();
    }

    public long getRefreshTokenExpirationMs() {
        return jwtProperties.getRefreshTokenExpirationMs();
    }

    public String getIssuer() {
        return jwtProperties.getIssuer();
    }

    private static SecretKey resolveSigningKey(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT secret must be configured");
        }
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            try {
                keyBytes = Decoders.BASE64.decode(secret);
            } catch (RuntimeException ex) {
                throw new IllegalStateException("JWT secret must be at least 256 bits", ex);
            }
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 256 bits");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
