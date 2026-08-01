package com.realestate.erp.audit;

import com.realestate.erp.constants.AppConstants;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Resolves the current auditor for JPA auditing.
 * Falls back to SYSTEM until authentication is implemented.
 */
@Component("auditorAware")
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.of(AppConstants.SYSTEM_USER);
        }
        return Optional.ofNullable(authentication.getName()).filter(name -> !name.isBlank())
                .or(() -> Optional.of(AppConstants.SYSTEM_USER));
    }
}
