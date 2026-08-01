package com.realestate.erp.controller;

import com.realestate.erp.config.AppProperties;
import com.realestate.erp.constants.ApiConstants;
import com.realestate.erp.constants.MessageConstants;
import com.realestate.erp.dto.HealthResponseDto;
import com.realestate.erp.response.ApiResponse;
import com.realestate.erp.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health", description = "Application health and readiness probes")
@RestController
@RequestMapping(ApiConstants.API_V1 + ApiConstants.HEALTH)
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;
    private final AppProperties appProperties;

    @Operation(summary = "Application health check")
    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponseDto>> health() {
        HealthResponseDto payload = healthService.getHealth(appProperties.name(), appProperties.version());
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.SUCCESS, payload));
    }
}
