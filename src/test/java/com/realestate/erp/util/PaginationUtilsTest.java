package com.realestate.erp.util;

import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.enums.SortDirection;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import static org.assertj.core.api.Assertions.assertThat;

class PaginationUtilsTest {

    @Test
    void toPageableAppliesDefaultsAndSort() {
        Pageable pageable = PaginationUtils.toPageable(new PageRequestDto(null, null, null, null));

        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("createdDate")).isNotNull();
        assertThat(pageable.getSort().getOrderFor("createdDate").getDirection().isDescending()).isTrue();
    }

    @Test
    void toPageableRespectsCustomValues() {
        Pageable pageable = PaginationUtils.toPageable(new PageRequestDto(2, 50, "id", SortDirection.ASC));

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(50);
        assertThat(pageable.getSort().getOrderFor("id").getDirection().isAscending()).isTrue();
    }
}
