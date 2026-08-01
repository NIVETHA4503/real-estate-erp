package com.realestate.erp.util;

import com.realestate.erp.enums.SortDirection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Sort;

import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SortUtils {

    public static Sort buildSort(String sortBy, SortDirection direction, Set<String> allowedFields, String defaultField) {
        String field = (sortBy == null || sortBy.isBlank() || !allowedFields.contains(sortBy))
                ? defaultField
                : sortBy;
        return direction == SortDirection.ASC ? Sort.by(field).ascending() : Sort.by(field).descending();
    }

    public static Sort.Direction toSpringDirection(SortDirection direction) {
        return direction == SortDirection.ASC ? Sort.Direction.ASC : Sort.Direction.DESC;
    }
}
