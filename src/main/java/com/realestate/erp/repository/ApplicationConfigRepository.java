package com.realestate.erp.repository;

import com.realestate.erp.entity.ApplicationConfig;

import java.util.List;
import java.util.Optional;

public interface ApplicationConfigRepository extends BaseRepository<ApplicationConfig> {

    Optional<ApplicationConfig> findByConfigKeyAndCompanyIsNullAndDeletedAtIsNull(String configKey);

    Optional<ApplicationConfig> findByConfigKeyAndCompanyIdAndDeletedAtIsNull(String configKey, Long companyId);

    List<ApplicationConfig> findByCompanyIsNullAndDeletedAtIsNull();
}
