package com.realestate.erp.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.realestate.erp.constants.MessageConstants;

import java.time.Instant;

/**
 * Standard API envelope for all REST responses.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        String errorCode,
        Instant timestamp,
        String path
) {

    public static <T> ApiResponse<T> success(T data) {
        return success(MessageConstants.SUCCESS, data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null, Instant.now(), null);
    }

    public static <T> ApiResponse<T> success(String message, T data, String path) {
        return new ApiResponse<>(true, message, data, null, Instant.now(), path);
    }

    public static <T> ApiResponse<T> failure(String message, String errorCode) {
        return new ApiResponse<>(false, message, null, errorCode, Instant.now(), null);
    }

    public static <T> ApiResponse<T> failure(String message, String errorCode, String path) {
        return new ApiResponse<>(false, message, null, errorCode, Instant.now(), path);
    }

    public static <T> ApiResponse<T> failure(String message, String errorCode, T data, String path) {
        return new ApiResponse<>(false, message, data, errorCode, Instant.now(), path);
    }
}
