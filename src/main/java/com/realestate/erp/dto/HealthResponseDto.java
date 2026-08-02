package com.realestate.erp.dto;

import java.time.Instant;

public record HealthResponseDto(
        String status,
        String application,
        String version,
        Instant timestamp
) {
}
