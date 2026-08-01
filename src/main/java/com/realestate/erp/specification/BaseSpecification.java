package com.realestate.erp.specification;

import com.realestate.erp.entity.BaseEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

/**
 * Reusable JPA Specifications for common BaseEntity filters.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BaseSpecification {

    public static <T extends BaseEntity> Specification<T> isActive() {
        return (Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) ->
                cb.isTrue(root.get("active"));
    }

    public static <T extends BaseEntity> Specification<T> isNotDeleted() {
        return (Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) ->
                cb.isNull(root.get("deletedAt"));
    }

    public static <T extends BaseEntity> Specification<T> activeAndNotDeleted() {
        return Specification.allOf(isActive(), isNotDeleted());
    }

    public static <T extends BaseEntity> Specification<T> belongsToCompany(Long companyId) {
        return (root, query, cb) -> {
            if (companyId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("company").get("id"), companyId);
        };
    }

    public static <T extends BaseEntity> Specification<T> attributeEquals(String attribute, Object value) {
        return (root, query, cb) -> {
            if (value == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(attribute), value);
        };
    }

    public static <T extends BaseEntity> Specification<T> attributeContainsIgnoreCase(String attribute, String value) {
        return (root, query, cb) -> {
            if (value == null || value.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(attribute)), "%" + value.toLowerCase() + "%");
        };
    }

    @SafeVarargs
    public static <T> Specification<T> and(Specification<T>... specs) {
        Specification<T> result = Specification.unrestricted();
        if (specs == null) {
            return result;
        }
        for (Specification<T> spec : specs) {
            if (spec != null) {
                result = result.and(spec);
            }
        }
        return result;
    }
}
