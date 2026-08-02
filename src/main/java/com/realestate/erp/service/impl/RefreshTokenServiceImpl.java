package com.realestate.erp.service.impl;

import com.realestate.erp.entity.Company;
import com.realestate.erp.entity.RefreshToken;
import com.realestate.erp.entity.UserAccount;
import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.exception.BusinessException;
import com.realestate.erp.repository.RefreshTokenRepository;
import com.realestate.erp.security.JwtTokenProvider;
import com.realestate.erp.service.RefreshTokenService;
import com.realestate.erp.util.TokenHashUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public RefreshToken store(UserAccount user, Company company, String rawRefreshToken, String ipAddress, String userAgent) {
        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setCompany(company);
        entity.setTokenHash(TokenHashUtils.sha256(rawRefreshToken));
        entity.setExpiresAt(Instant.now().plusMillis(jwtTokenProvider.getRefreshTokenExpirationMs()));
        entity.setIpAddress(ipAddress);
        entity.setUserAgent(userAgent);
        return refreshTokenRepository.save(entity);
    }

    @Override
    @Transactional
    public RefreshToken requireActive(String rawRefreshToken) {
        String tokenHash = TokenHashUtils.sha256(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHashAndDeletedAtIsNull(tokenHash)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID));

        Instant now = Instant.now();
        if (stored.getRevokedAt() != null) {
            // Refresh token reuse detection — revoke entire token family for the user
            log.warn("Refresh token reuse detected for userId={}", stored.getUser().getId());
            revokeAllForUser(stored.getUser().getId(), now, "SYSTEM");
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        if (stored.getExpiresAt().isBefore(now) || stored.isDeleted()) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        return stored;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RefreshToken> findUsable(String rawRefreshToken) {
        String tokenHash = TokenHashUtils.sha256(rawRefreshToken);
        return refreshTokenRepository.findByTokenHashAndDeletedAtIsNull(tokenHash)
                .filter(token -> token.getRevokedAt() == null)
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()));
    }

    @Override
    @Transactional
    public void revoke(RefreshToken token, Instant now) {
        token.setRevokedAt(now);
        refreshTokenRepository.save(token);
    }

    @Override
    @Transactional
    public void revokeAllForUser(Long userId, Instant now, String actor) {
        refreshTokenRepository.revokeAllActiveForUser(userId, now, actor == null ? "SYSTEM" : actor);
    }
}
