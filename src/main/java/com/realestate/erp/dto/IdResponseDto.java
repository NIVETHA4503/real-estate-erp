package com.realestate.erp.dto;

import java.util.UUID;

/**
 * Public identifier wrapper — always UUID {@code publicId}, never internal Long id.
 */
public record IdResponseDto(UUID publicId) {

    public static IdResponseDto of(UUID publicId) {
        return new IdResponseDto(publicId);
    }
}
