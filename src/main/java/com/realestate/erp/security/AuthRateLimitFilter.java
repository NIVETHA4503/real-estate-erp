package com.realestate.erp.security;

import com.realestate.erp.constants.ApiConstants;
import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.response.ApiResponse;
import com.realestate.erp.util.ClientIpResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
@RequiredArgsConstructor
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private final AuthRateLimiter authRateLimiter;
    private final JsonMapper jsonMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String context = request.getContextPath() == null ? "" : request.getContextPath();
        String relative = path.startsWith(context) ? path.substring(context.length()) : path;
        return !(relative.equals(ApiConstants.API_V1 + ApiConstants.AUTH + "/login")
                || relative.equals(ApiConstants.API_V1 + ApiConstants.AUTH + "/refresh"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String ip = ClientIpResolver.resolve(request);
        String key = request.getMethod() + ":" + request.getRequestURI() + ":" + ip;
        if (!authRateLimiter.tryConsume(key)) {
            response.setStatus(ErrorCode.RATE_LIMIT_EXCEEDED.getHttpStatus().value());
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ApiResponse<Object> body = ApiResponse.failure(
                    ErrorCode.RATE_LIMIT_EXCEEDED.getDefaultMessage(),
                    ErrorCode.RATE_LIMIT_EXCEEDED.getCode(),
                    request.getRequestURI());
            jsonMapper.writeValue(response.getOutputStream(), body);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
