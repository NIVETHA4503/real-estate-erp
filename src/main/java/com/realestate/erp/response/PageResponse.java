package com.realestate.erp.response;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Pagination metadata wrapper used by list APIs.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean empty,
        String sort
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        String sort = page.getSort().isSorted() ? page.getSort().toString() : null;
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty(),
                sort
        );
    }

    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / (double) size);
        return new PageResponse<>(
                content,
                page,
                size,
                totalElements,
                totalPages,
                page == 0,
                page + 1 >= totalPages,
                content == null || content.isEmpty(),
                null
        );
    }
}
