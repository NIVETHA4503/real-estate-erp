package com.realestate.erp.repository;

import com.realestate.erp.entity.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;
import java.util.UUID;

/**
 * Base repository contract for all aggregate roots.
 * Internal PK is {@code Long}; public API lookups use {@code publicId}.
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity>
        extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {

    Optional<T> findByPublicId(UUID publicId);

    Optional<T> findByPublicIdAndDeletedAtIsNull(UUID publicId);

    boolean existsByPublicIdAndDeletedAtIsNull(UUID publicId);
}
