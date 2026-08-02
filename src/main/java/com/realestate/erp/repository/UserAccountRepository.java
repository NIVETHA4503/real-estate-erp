package com.realestate.erp.repository;

import com.realestate.erp.entity.UserAccount;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository extends BaseRepository<UserAccount> {

    @EntityGraph(attributePaths = {"roles", "roles.permissions", "company"})
    @Query("""
            select u from UserAccount u
            where u.company.id = :companyId
              and u.deletedAt is null
              and (lower(u.username) = lower(:login) or lower(u.email) = lower(:login))
            """)
    Optional<UserAccount> findWithAccessByCompanyIdAndLogin(
            @Param("companyId") Long companyId,
            @Param("login") String login);

    @EntityGraph(attributePaths = {"roles", "roles.permissions", "company"})
    @Query("""
            select u from UserAccount u
            where u.publicId = :publicId
              and u.deletedAt is null
            """)
    Optional<UserAccount> findWithAccessByPublicId(@Param("publicId") UUID publicId);

    @EntityGraph(attributePaths = {"roles", "roles.permissions", "company"})
    @Query("""
            select u from UserAccount u
            where u.id = :id
              and u.deletedAt is null
            """)
    Optional<UserAccount> findWithAccessById(@Param("id") Long id);

    boolean existsByCompanyIdAndUsernameIgnoreCaseAndDeletedAtIsNull(Long companyId, String username);

    boolean existsByCompanyIdAndEmailIgnoreCaseAndDeletedAtIsNull(Long companyId, String email);
}
