package com.realestate.erp.repository;

import com.realestate.erp.entity.Company;

import java.util.Optional;

public interface CompanyRepository extends BaseRepository<Company> {

    Optional<Company> findByCompanyCodeAndDeletedAtIsNull(String companyCode);

    boolean existsByCompanyCodeAndDeletedAtIsNull(String companyCode);
}
