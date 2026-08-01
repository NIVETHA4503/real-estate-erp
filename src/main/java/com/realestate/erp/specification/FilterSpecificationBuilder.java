package com.realestate.erp.specification;

import com.realestate.erp.dto.FilterRequestDto;
import com.realestate.erp.entity.BaseEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Builds Specifications from generic filter maps with allow-listed attributes.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FilterSpecificationBuilder {

    public static <T extends BaseEntity> Specification<T> build(
            FilterRequestDto filterRequest,
            Set<String> allowedExactFields,
            Set<String> allowedLikeFields,
            Function<String, Specification<T>> searchSpecFactory) {

        Specification<T> specification = BaseSpecification.activeAndNotDeleted();

        if (filterRequest == null) {
            return specification;
        }

        if (filterRequest.hasFilters()) {
            for (Map.Entry<String, String> entry : filterRequest.filters().entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (value == null || value.isBlank()) {
                    continue;
                }
                if (allowedExactFields != null && allowedExactFields.contains(key)) {
                    specification = specification.and(BaseSpecification.attributeEquals(key, value));
                } else if (allowedLikeFields != null && allowedLikeFields.contains(key)) {
                    specification = specification.and(BaseSpecification.attributeContainsIgnoreCase(key, value));
                }
            }
        }

        if (filterRequest.hasSearch() && searchSpecFactory != null) {
            specification = specification.and(searchSpecFactory.apply(filterRequest.search()));
        }

        return specification;
    }
}
