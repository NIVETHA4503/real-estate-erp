package com.realestate.erp.util;

import com.realestate.erp.constants.AppConstants;
import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.enums.SortDirection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PaginationUtils {

    public static Pageable toPageable(PageRequestDto request) {
        int page = request.page() == null ? AppConstants.DEFAULT_PAGE_NUMBER : request.page();
        int size = request.size() == null ? AppConstants.DEFAULT_PAGE_SIZE : Math.min(request.size(), AppConstants.MAX_PAGE_SIZE);
        String sortBy = request.sortBy() == null || request.sortBy().isBlank() ? "createdDate" : request.sortBy();
        SortDirection direction = request.sortDirection() == null ? SortDirection.DESC : request.sortDirection();
        Sort sort = direction == SortDirection.ASC
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        return PageRequest.of(page, size, sort);
    }

    public static Pageable toPageable(Integer page, Integer size, String sortBy, String sortDirection) {
        return toPageable(new PageRequestDto(
                page,
                size,
                sortBy,
                SortDirection.fromValue(sortDirection)));
    }
}
