package com.realestate.erp.response;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void successWrapperContainsData() {
        ApiResponse<String> response = ApiResponse.success("ok");

        assertThat(response.success()).isTrue();
        assertThat(response.data()).isEqualTo("ok");
        assertThat(response.errorCode()).isNull();
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void failureWrapperContainsErrorCode() {
        ApiResponse<Object> response = ApiResponse.failure("boom", "ERP-0001");

        assertThat(response.success()).isFalse();
        assertThat(response.errorCode()).isEqualTo("ERP-0001");
        assertThat(response.message()).isEqualTo("boom");
    }
}
