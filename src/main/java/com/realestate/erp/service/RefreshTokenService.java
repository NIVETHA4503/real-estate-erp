package com.realestate.erp.service;

import com.realestate.erp.entity.Company;
import com.realestate.erp.entity.RefreshToken;
import com.realestate.erp.entity.UserAccount;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenService {

    RefreshToken store(UserAccount user, Company company, String rawRefreshToken, String ipAddress, String userAgent);

    /**
     * Validates token for refresh rotation. Revoked token presentation triggers reuse detection.
     */
    RefreshToken requireActive(String rawRefreshToken);

    /**
     * Lookup for logout (idempotent) — does not trigger reuse detection.
     */
    Optional<RefreshToken> findUsable(String rawRefreshToken);

    void revoke(RefreshToken token, Instant now);

    void revokeAllForUser(Long userId, Instant now, String actor);
}
