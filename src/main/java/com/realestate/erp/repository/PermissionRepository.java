package com.realestate.erp.repository;

import com.realestate.erp.entity.Permission;

import java.util.Optional;

public interface PermissionRepository extends BaseRepository<Permission> {

    Optional<Permission> findByCodeAndDeletedAtIsNull(String code);
}
