package com.realestate.erp.service;

import com.realestate.erp.dto.HealthResponseDto;

public interface HealthService {

    HealthResponseDto getHealth(String applicationName, String version);
}
