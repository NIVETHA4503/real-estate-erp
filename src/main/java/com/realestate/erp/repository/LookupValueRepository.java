package com.realestate.erp.repository;

import com.realestate.erp.entity.LookupValue;
import com.realestate.erp.enums.LookupCategory;

import java.util.List;
import java.util.Optional;

public interface LookupValueRepository extends BaseRepository<LookupValue> {

    List<LookupValue> findByCategoryAndDeletedAtIsNullOrderBySortOrderAsc(LookupCategory category);

    Optional<LookupValue> findByCategoryAndCodeAndDeletedAtIsNull(LookupCategory category, String code);
}
