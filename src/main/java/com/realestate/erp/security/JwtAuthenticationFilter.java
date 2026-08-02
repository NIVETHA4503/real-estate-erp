package com.realestate.erp.security;

import com.realestate.erp.constants.ApiConstants;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import com.realestate.erp.security.userdetails.CustomUserDetailsService;
import com.realestate.erp.tenant.TenantContext;
import com.realestate.erp.tenant.TenantContextHolder;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(ApiConstants.BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(ApiConstants.BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtTokenProvider.parseClaims(token);
            if (!jwtTokenProvider.isAccessToken(claims)) {
                filterChain.doFilter(request, response);
                return;
            }

            UUID userPublicId = jwtTokenProvider.getUserPublicId(claims);
            UUID companyPublicId = jwtTokenProvider.getCompanyPublicId(claims);
            AuthenticatedUser principal = userDetailsService.loadByPublicId(userPublicId);
            if (!principal.isEnabled()) {
                filterChain.doFilter(request, response);
                return;
            }

            // Multi-tenant claim binding — prevent cross-tenant token misuse
            if (!principal.getCompanyPublicId().equals(companyPublicId)) {
                log.warn("JWT tenant claim mismatch for userPublicId={}", userPublicId);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal, null, principal.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            TenantContextHolder.set(new TenantContext(
                    principal.getCompanyId(),
                    principal.getCompanyPublicId(),
                    principal.getCompanyCode()));
        } catch (Exception ex) {
            // Never log token material or stack traces at info/warn for auth noise
            log.debug("JWT authentication rejected");
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
