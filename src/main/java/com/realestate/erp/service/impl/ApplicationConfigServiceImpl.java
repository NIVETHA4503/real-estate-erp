package com.realestate.erp.service.impl;

import com.realestate.erp.entity.ApplicationConfig;
import com.realestate.erp.exception.ResourceNotFoundException;
import com.realestate.erp.repository.ApplicationConfigRepository;
import com.realestate.erp.service.ApplicationConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApplicationConfigServiceImpl implements ApplicationConfigService {

    private final ApplicationConfigRepository applicationConfigRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "defaultCache", key = "'cfg:' + #key")
    public Optional<String> getValue(String key) {
        return applicationConfigRepository.findByConfigKeyAndCompanyIsNullAndDeletedAtIsNull(key)
                .map(ApplicationConfig::getConfigValue);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "defaultCache", key = "'cfg:' + #key + ':' + #companyId")
    public Optional<String> getValue(String key, Long companyId) {
        if (companyId != null) {
            Optional<String> tenantValue = applicationConfigRepository
                    .findByConfigKeyAndCompanyIdAndDeletedAtIsNull(key, companyId)
                    .map(ApplicationConfig::getConfigValue);
            if (tenantValue.isPresent()) {
                return tenantValue;
            }
        }
        return getValue(key);
    }

    @Override
    @Transactional(readOnly = true)
    public String getRequired(String key) {
        return getValue(key).orElseThrow(() -> new ResourceNotFoundException("ApplicationConfig", key));
    }

    @Override
    @Transactional(readOnly = true)
    public int getInt(String key, int defaultValue) {
        return getValue(key).map(Integer::parseInt).orElse(defaultValue);
    }
}
