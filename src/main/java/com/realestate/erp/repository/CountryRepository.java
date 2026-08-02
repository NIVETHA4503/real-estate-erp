package com.realestate.erp.repository;

import com.realestate.erp.entity.Country;

import java.util.Optional;

public interface CountryRepository extends BaseRepository<Country> {

    Optional<Country> findByCodeAndDeletedAtIsNull(String code);
}
