package com.realestate.erp.service.impl;

import com.realestate.erp.activity.ActivityLogService;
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
import com.realestate.erp.enums.CompanyStatus;
import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.enums.UserStatus;
import com.realestate.erp.exception.BusinessException;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.repository.UserAccountRepository;
import com.realestate.erp.security.JwtTokenProvider;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import com.realestate.erp.security.userdetails.CustomUserDetailsService;
import com.realestate.erp.service.AuthService;
import com.realestate.erp.service.LoginAttemptService;
import com.realestate.erp.service.RefreshTokenService;
import com.realestate.erp.tenant.TenantContext;
import com.realestate.erp.tenant.TenantContextHolder;
import com.realestate.erp.util.SecurityUtils;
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

    /**
     * Dummy BCrypt hash used for constant-time password verification when the user is unknown.
     */
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$12$EUPWIiypLB9TlFWTNlTjFu.yoPzft5x/6YaIpOgGuIgeGsUjXigPC";

    private final CompanyRepository companyRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional
    public AuthTokenResponseDto login(LoginRequestDto request, String ipAddress, String userAgent) {
        Company company = companyRepository.findByCompanyCodeAndDeletedAtIsNull(request.companyCode())
                .orElse(null);

        UserAccount user = null;
        if (company != null) {
            user = userAccountRepository
                    .findWithAccessByCompanyIdAndLogin(company.getId(), request.usernameOrEmail().trim())
                    .orElse(null);
        }

        // Constant-time style verification to reduce user-enumeration timing signal
        String hashToCheck = user != null ? user.getPasswordHash() : DUMMY_PASSWORD_HASH;
        boolean passwordMatches = passwordEncoder.matches(request.password(), hashToCheck);

        if (company == null || user == null || !passwordMatches) {
            if (user != null) {
                loginAttemptService.registerFailure(user, Instant.now());
            }
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        assertCompanyMatch(user, company);
        assertCompanyEligible(company);
        Instant now = Instant.now();

        if (user.getStatus() == UserStatus.INACTIVE || !user.isActive()) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }
        if (user.isLocked(now)) {
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }

        loginAttemptService.reset(user);
        user.setLastLoginAt(now);
        userAccountRepository.save(user);

        TenantContextHolder.set(new TenantContext(company.getId(), company.getPublicId(), company.getCompanyCode()));
        safelyLogLogin(ipAddress, userAgent);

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

        RefreshToken stored = refreshTokenService.requireActive(request.refreshToken());
        Instant now = Instant.now();

        UserAccount user = stored.getUser();
        if (user.isDeleted() || !user.isActive() || user.getStatus() != UserStatus.ACTIVE || user.isLocked(now)) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }

        Company company = user.getCompany();
        assertCompanyEligible(company);
        UUID claimCompanyPublicId = jwtTokenProvider.getCompanyPublicId(claims);
        if (!company.getPublicId().equals(claimCompanyPublicId)) {
            throw new BusinessException(ErrorCode.TENANT_MISMATCH);
        }

        refreshTokenService.revoke(stored, now);
        AuthenticatedUser principal = userDetailsService.toAuthenticatedUser(user);
        String newRefresh = jwtTokenProvider.generateRefreshToken(principal);
        stored.setReplacedBy(com.realestate.erp.util.TokenHashUtils.sha256(newRefresh));

        TenantContextHolder.set(new TenantContext(company.getId(), company.getPublicId(), company.getCompanyCode()));

        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        refreshTokenService.store(user, company, newRefresh, ipAddress, userAgent);
        return toTokenResponse(principal, accessToken, newRefresh);
    }

    @Override
    @Transactional
    public void logout(LogoutRequestDto request) {
        refreshTokenService.findUsable(request.refreshToken()).ifPresent(token -> {
            refreshTokenService.revoke(token, Instant.now());
            if (token.getCompany() != null) {
                TenantContextHolder.set(new TenantContext(
                        token.getCompany().getId(),
                        token.getCompany().getPublicId(),
                        token.getCompany().getCompanyCode()));
            }
            safelyLogLogout(token.getIpAddress(), token.getUserAgent());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUserResponseDto me() {
        AuthenticatedUser principal = SecurityUtils.getCurrentUser()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

        UserAccount user = userAccountRepository.findWithAccessByPublicId(principal.getUserPublicId())
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

        if (!user.getCompany().getId().equals(principal.getCompanyId())
                || !user.getCompany().getPublicId().equals(principal.getCompanyPublicId())) {
            throw new BusinessException(ErrorCode.TENANT_MISMATCH);
        }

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

    private AuthTokenResponseDto issueTokens(
            AuthenticatedUser principal,
            UserAccount user,
            Company company,
            String ipAddress,
            String userAgent) {
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);
        refreshTokenService.store(user, company, refreshToken, ipAddress, userAgent);
        return toTokenResponse(principal, accessToken, refreshToken);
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

    private void assertCompanyEligible(Company company) {
        if (company == null || company.isDeleted() || !company.isActive()) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }
        CompanyStatus status = company.getStatus();
        if (status == CompanyStatus.SUSPENDED || status == CompanyStatus.EXPIRED || status == CompanyStatus.INACTIVE) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }
    }

    private void safelyLogLogin(String ipAddress, String userAgent) {
        try {
            activityLogService.logLogin(ipAddress, userAgent);
        } catch (RuntimeException ex) {
            log.warn("Failed to persist login activity log");
        }
    }

    private void safelyLogLogout(String ipAddress, String userAgent) {
        try {
            activityLogService.logLogout(ipAddress, userAgent);
        } catch (RuntimeException ex) {
            log.warn("Failed to persist logout activity log");
        }
    }
}
