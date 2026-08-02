package com.realestate.erp.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(
        @NotBlank
        @Size(max = 50)
        String companyCode,

        @NotBlank
        @Size(max = 150)
        String usernameOrEmail,

        @NotBlank
        @Size(min = 8, max = 100)
        String password
) {
}
