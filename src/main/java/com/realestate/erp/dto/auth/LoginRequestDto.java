package com.realestate.erp.dto.auth;

import com.realestate.erp.validation.StrongPassword;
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
        @StrongPassword
        String password
) {
}
