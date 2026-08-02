package com.realestate.erp.dto.auth;

import java.util.List;
import java.util.UUID;

public record AuthTokenResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInMs,
        UUID userPublicId,
        UUID companyPublicId,
        String companyCode,
        String username,
        List<String> roles,
        List<String> permissions
) {
}
