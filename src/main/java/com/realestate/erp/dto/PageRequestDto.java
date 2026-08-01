package com.realestate.erp.dto;

import com.realestate.erp.constants.AppConstants;
import com.realestate.erp.enums.SortDirection;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Common pagination / sorting request DTO.
 */
public record PageRequestDto(
        @PositiveOrZero
        Integer page,

        @Min(1)
        @Max(AppConstants.MAX_PAGE_SIZE)
        Integer size,

        String sortBy,

        SortDirection sortDirection
) {

    public PageRequestDto {
        page = page == null ? AppConstants.DEFAULT_PAGE_NUMBER : page;
        size = size == null ? AppConstants.DEFAULT_PAGE_SIZE : size;
        sortBy = (sortBy == null || sortBy.isBlank()) ? "createdDate" : sortBy;
        sortDirection = sortDirection == null ? SortDirection.DESC : sortDirection;
    }
}
