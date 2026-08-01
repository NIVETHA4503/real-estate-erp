package com.realestate.erp.service.impl;

import com.realestate.erp.dto.HealthResponseDto;
import com.realestate.erp.service.HealthService;
import com.realestate.erp.util.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    @Override
    public HealthResponseDto getHealth(String applicationName, String version) {
        log.debug("Health check requested for {}", applicationName);
        return new HealthResponseDto("UP", applicationName, version, DateTimeUtils.nowUtc());
    }
}
