package com.realestate.erp.util;

import com.realestate.erp.constants.AppConstants;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

/**
 * Security helper utilities for authenticated principal access.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityUtils {

    public static Optional<Authentication> getAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
    }

    public static Optional<AuthenticatedUser> getCurrentUser() {
        return getAuthentication()
                .filter(Authentication::isAuthenticated)
                .filter(auth -> !(auth instanceof AnonymousAuthenticationToken))
                .map(Authentication::getPrincipal)
                .filter(AuthenticatedUser.class::isInstance)
                .map(AuthenticatedUser.class::cast);
    }

    public static String getCurrentUsername() {
        return getCurrentUser()
                .map(AuthenticatedUser::getUsername)
                .or(() -> getAuthentication()
                        .filter(Authentication::isAuthenticated)
                        .filter(auth -> !(auth instanceof AnonymousAuthenticationToken))
                        .map(Authentication::getName)
                        .filter(name -> name != null && !name.isBlank()))
                .orElse(AppConstants.SYSTEM_USER);
    }

    public static Optional<UUID> getCurrentUserPublicId() {
        return getCurrentUser().map(AuthenticatedUser::getUserPublicId);
    }

    public static Optional<Long> getCurrentCompanyId() {
        return getCurrentUser().map(AuthenticatedUser::getCompanyId);
    }

    public static boolean isAuthenticated() {
        return getCurrentUser().isPresent();
    }
}
