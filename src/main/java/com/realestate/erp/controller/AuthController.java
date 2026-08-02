package com.realestate.erp.controller;

import com.realestate.erp.constants.ApiConstants;
import com.realestate.erp.constants.MessageConstants;
import com.realestate.erp.dto.auth.AuthTokenResponseDto;
import com.realestate.erp.dto.auth.CurrentUserResponseDto;
import com.realestate.erp.dto.auth.LoginRequestDto;
import com.realestate.erp.dto.auth.LogoutRequestDto;
import com.realestate.erp.dto.auth.RefreshTokenRequestDto;
import com.realestate.erp.response.ApiResponse;
import com.realestate.erp.service.AuthService;
import com.realestate.erp.util.ClientIpResolver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "JWT login, refresh, logout, and current user")
@RestController
@RequestMapping(ApiConstants.API_V1 + "/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login with company code and credentials")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthTokenResponseDto>> login(
            @Valid @RequestBody LoginRequestDto request,
            HttpServletRequest servletRequest) {
        AuthTokenResponseDto tokens = authService.login(
                request,
                ClientIpResolver.resolve(servletRequest),
                ClientIpResolver.truncateUserAgent(servletRequest.getHeader("User-Agent")));
        return ResponseEntity.ok(ApiResponse.success("Login successful", tokens));
    }

    @Operation(summary = "Refresh access token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthTokenResponseDto>> refresh(
            @Valid @RequestBody RefreshTokenRequestDto request,
            HttpServletRequest servletRequest) {
        AuthTokenResponseDto tokens = authService.refresh(
                request,
                ClientIpResolver.resolve(servletRequest),
                ClientIpResolver.truncateUserAgent(servletRequest.getHeader("User-Agent")));
        return ResponseEntity.ok(ApiResponse.success(tokens));
    }

    @Operation(summary = "Logout and revoke refresh token")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequestDto request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.SUCCESS, null));
    }

    @Operation(summary = "Get current authenticated user")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CurrentUserResponseDto>> me() {
        return ResponseEntity.ok(ApiResponse.success(authService.me()));
    }
}
