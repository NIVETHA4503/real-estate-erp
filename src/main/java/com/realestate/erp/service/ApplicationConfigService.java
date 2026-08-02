package com.realestate.erp.service;

import java.util.Optional;

public interface ApplicationConfigService {

    Optional<String> getValue(String key);

    Optional<String> getValue(String key, Long companyId);

    String getRequired(String key);

    int getInt(String key, int defaultValue);
}
