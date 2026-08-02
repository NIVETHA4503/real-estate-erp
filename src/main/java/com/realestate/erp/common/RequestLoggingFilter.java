package com.realestate.erp.common;

import com.realestate.erp.constants.ApiConstants;
import com.realestate.erp.tenant.TenantContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String requestId = firstNonBlank(
                request.getHeader(ApiConstants.HEADER_REQUEST_ID),
                UUID.randomUUID().toString());
        String correlationId = firstNonBlank(
                request.getHeader(ApiConstants.HEADER_CORRELATION_ID),
                requestId);
        String tenantId = request.getHeader(ApiConstants.HEADER_TENANT_ID);

        MDC.put("requestId", requestId);
        MDC.put("correlationId", correlationId);
        if (tenantId != null) {
            MDC.put("tenantId", tenantId);
        }

        RequestContextHolder.set(new RequestContext(requestId, correlationId, tenantId, request.getRequestURI()));
        response.setHeader(ApiConstants.HEADER_REQUEST_ID, requestId);
        response.setHeader(ApiConstants.HEADER_CORRELATION_ID, correlationId);

        long started = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - started;
            log.info("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), response.getStatus(), duration);
            RequestContextHolder.clear();
            TenantContextHolder.clear();
            MDC.clear();
        }
    }

    private String firstNonBlank(String primary, String fallback) {
        return primary == null || primary.isBlank() ? fallback : primary;
    }
}
