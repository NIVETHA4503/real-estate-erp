package com.realestate.erp.service.impl;

import com.realestate.erp.activity.ActivityLogService;
import com.realestate.erp.constants.ConfigKeys;
import com.realestate.erp.dto.auth.AuthTokenResponseDto;
import com.realestate.erp.dto.auth.CurrentUserResponseDto;
import com.realestate.erp.dto.auth.LoginRequestDto;
import com.realestate.erp.dto.auth.LogoutRequestDto;
import com.realestate.erp.dto.auth.RefreshTokenRequestDto;
import com.realestate.erp.entity.Company;
import com.realestate.erp.entity.Permission;
import com.realestate.erp.entity.RefreshToken;
import com.realestate.erp.entity.Role;
import com.realestate.erp.entity.UserAccount;
import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.enums.UserStatus;
import com.realestate.erp.exception.BusinessException;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.repository.RefreshTokenRepository;
import com.realestate.erp.repository.UserAccountRepository;
import com.realestate.erp.security.JwtTokenProvider;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import com.realestate.erp.security.userdetails.CustomUserDetailsService;
import com.realestate.erp.service.ApplicationConfigService;
import com.realestate.erp.service.AuthService;
import com.realestate.erp.tenant.TenantContext;
import com.realestate.erp.tenant.TenantContextHolder;
import com.realestate.erp.util.SecurityUtils;
import com.realestate.erp.util.TokenHashUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final CompanyRepository companyRepository;
    private final UserAccountRepository userAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final ApplicationConfigService applicationConfigService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional
    public AuthTokenResponseDto login(LoginRequestDto request, String ipAddress, String userAgent) {
        Company company = companyRepository.findByCompanyCodeAndDeletedAtIsNull(request.companyCode())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        UserAccount user = userAccountRepository
                .findWithAccessByCompanyIdAndLogin(company.getId(), request.usernameOrEmail().trim())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        assertCompanyMatch(user, company);
        Instant now = Instant.now();

        if (user.getStatus() == UserStatus.INACTIVE || !user.isActive()) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }
        if (user.isLocked(now)) {
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            registerFailedLogin(user, now);
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        if (user.getStatus() == UserStatus.LOCKED) {
            user.setStatus(UserStatus.ACTIVE);
        }
        user.setLastLoginAt(now);
        userAccountRepository.save(user);

        TenantContextHolder.set(new TenantContext(company.getId(), company.getPublicId(), company.getCompanyCode()));
        activityLogService.logLogin(ipAddress, userAgent);

        AuthenticatedUser principal = userDetailsService.toAuthenticatedUser(user);
        return issueTokens(principal, user, company, ipAddress, userAgent);
    }

    @Override
    @Transactional
    public AuthTokenResponseDto refresh(RefreshTokenRequestDto request, String ipAddress, String userAgent) {
        Claims claims = jwtTokenProvider.parseClaims(request.refreshToken());
        if (!jwtTokenProvider.isRefreshToken(claims)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        String tokenHash = TokenHashUtils.sha256(request.refreshToken());
        RefreshToken stored = refreshTokenRepository.findByTokenHashAndDeletedAtIsNull(tokenHash)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID));

        Instant now = Instant.now();
        if (!stored.isActive(now)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        UserAccount user = stored.getUser();
        if (user.isDeleted() || !user.isActive() || user.getStatus() != UserStatus.ACTIVE || user.isLocked(now)) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }

        stored.setRevokedAt(now);
        String newRefresh = jwtTokenProvider.generateRefreshToken(userDetailsService.toAuthenticatedUser(user));
        stored.setReplacedBy(TokenHashUtils.sha256(newRefresh));
        refreshTokenRepository.save(stored);

        Company company = user.getCompany();
        TenantContextHolder.set(new TenantContext(company.getId(), company.getPublicId(), company.getCompanyCode()));

        AuthenticatedUser principal = userDetailsService.toAuthenticatedUser(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        persistRefreshToken(user, company, newRefresh, ipAddress, userAgent);

        return toTokenResponse(principal, accessToken, newRefresh);
    }

    @Override
    @Transactional
    public void logout(LogoutRequestDto request) {
        String tokenHash = TokenHashUtils.sha256(request.refreshToken());
        refreshTokenRepository.findByTokenHashAndDeletedAtIsNull(tokenHash).ifPresent(token -> {
            token.setRevokedAt(Instant.now());
            refreshTokenRepository.save(token);
            if (token.getCompany() != null) {
                TenantContextHolder.set(new TenantContext(
                        token.getCompany().getId(),
                        token.getCompany().getPublicId(),
                        token.getCompany().getCompanyCode()));
            }
            activityLogService.logLogout(token.getIpAddress(), token.getUserAgent());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUserResponseDto me() {
        AuthenticatedUser principal = SecurityUtils.getCurrentUser()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

        UserAccount user = userAccountRepository.findWithAccessByPublicId(principal.getUserPublicId())
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

        List<String> roles = user.getRoles().stream()
                .map(Role::getCode)
                .sorted()
                .toList();
        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .distinct()
                .sorted()
                .toList();

        return new CurrentUserResponseDto(
                user.getPublicId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getMobile(),
                user.getCompany().getPublicId(),
                user.getCompany().getCompanyCode(),
                user.getCompany().getCompanyName(),
                roles,
                permissions);
    }

    private void registerFailedLogin(UserAccount user, Instant now) {
        int maxAttempts = applicationConfigService.getInt(ConfigKeys.MAX_LOGIN_ATTEMPTS, 5);
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= maxAttempts) {
            user.setStatus(UserStatus.LOCKED);
            user.setLockedUntil(now.plusSeconds(15 * 60L));
            log.warn("User {} locked after {} failed attempts", user.getPublicId(), attempts);
        }
        userAccountRepository.save(user);
    }

    private AuthTokenResponseDto issueTokens(
            AuthenticatedUser principal,
            UserAccount user,
            Company company,
            String ipAddress,
            String userAgent) {
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);
        persistRefreshToken(user, company, refreshToken, ipAddress, userAgent);
        return toTokenResponse(principal, accessToken, refreshToken);
    }

    private void persistRefreshToken(
            UserAccount user,
            Company company,
            String rawRefreshToken,
            String ipAddress,
            String userAgent) {
        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setCompany(company);
        entity.setTokenHash(TokenHashUtils.sha256(rawRefreshToken));
        entity.setExpiresAt(Instant.now().plusMillis(jwtTokenProvider.getRefreshTokenExpirationMs()));
        entity.setIpAddress(ipAddress);
        entity.setUserAgent(userAgent);
        refreshTokenRepository.save(entity);
    }

    private AuthTokenResponseDto toTokenResponse(AuthenticatedUser principal, String accessToken, String refreshToken) {
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .sorted()
                .toList();
        List<String> permissions = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> !a.startsWith("ROLE_"))
                .sorted(Comparator.naturalOrder())
                .toList();

        return new AuthTokenResponseDto(
                accessToken,
                refreshToken,
                "Bearer",
                jwtTokenProvider.getAccessTokenExpirationMs(),
                principal.getUserPublicId(),
                principal.getCompanyPublicId(),
                principal.getCompanyCode(),
                principal.getUsername(),
                roles,
                permissions);
    }

    private void assertCompanyMatch(UserAccount user, Company company) {
        if (user.getCompany() == null || !user.getCompany().getId().equals(company.getId())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
    }
}
