package com.realestate.erp.dto;

import java.util.Collections;
import java.util.Map;

/**
 * Generic filter bag for list endpoints.
 * Business modules map keys to JPA Specifications.
 */
public record FilterRequestDto(
        Map<String, String> filters,
        String search
) {

    public FilterRequestDto {
        filters = filters == null ? Map.of() : Collections.unmodifiableMap(filters);
        search = search == null ? null : search.trim();
    }

    public boolean hasFilters() {
        return filters != null && !filters.isEmpty();
    }

    public boolean hasSearch() {
        return search != null && !search.isBlank();
    }
}
