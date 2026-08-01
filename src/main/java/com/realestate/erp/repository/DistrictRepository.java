package com.realestate.erp.repository;

import com.realestate.erp.entity.District;

import java.util.List;

public interface DistrictRepository extends BaseRepository<District> {

    List<District> findByStateIdAndDeletedAtIsNullOrderByNameAsc(Long stateId);
}
