package com.realestate.erp.repository;

import com.realestate.erp.entity.RefreshToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends BaseRepository<RefreshToken> {

    @EntityGraph(attributePaths = {"user", "user.roles", "user.roles.permissions", "user.company", "company"})
    Optional<RefreshToken> findByTokenHashAndDeletedAtIsNull(String tokenHash);

    @Modifying
    @Query("""
            update RefreshToken rt
               set rt.revokedAt = :revokedAt,
                   rt.modifiedBy = :modifiedBy,
                   rt.modifiedDate = :revokedAt
             where rt.user.id = :userId
               and rt.revokedAt is null
               and rt.deletedAt is null
            """)
    int revokeAllActiveForUser(
            @Param("userId") Long userId,
            @Param("revokedAt") Instant revokedAt,
            @Param("modifiedBy") String modifiedBy);
}
