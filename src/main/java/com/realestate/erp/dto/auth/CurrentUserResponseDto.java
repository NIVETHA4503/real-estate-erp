package com.realestate.erp.dto.auth;

import java.util.List;
import java.util.UUID;

public record CurrentUserResponseDto(
        UUID publicId,
        String username,
        String email,
        String firstName,
        String lastName,
        String mobile,
        UUID companyPublicId,
        String companyCode,
        String companyName,
        List<String> roles,
        List<String> permissions
) {
}
