package com.realestate.erp.repository;

import com.realestate.erp.entity.State;

import java.util.List;

public interface StateRepository extends BaseRepository<State> {

    List<State> findByCountryIdAndDeletedAtIsNullOrderByNameAsc(Long countryId);
}
