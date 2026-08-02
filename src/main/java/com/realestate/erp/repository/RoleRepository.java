package com.realestate.erp.repository;

import com.realestate.erp.entity.Role;

import java.util.Optional;

public interface RoleRepository extends BaseRepository<Role> {

    Optional<Role> findByCodeAndDeletedAtIsNull(String code);
}
