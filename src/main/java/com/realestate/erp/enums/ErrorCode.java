package com.realestate.erp.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Generic
    INTERNAL_SERVER_ERROR("ERP-0001", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    BAD_REQUEST("ERP-0002", "Bad request", HttpStatus.BAD_REQUEST),
    VALIDATION_ERROR("ERP-0003", "Validation error", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND("ERP-0004", "Resource not found", HttpStatus.NOT_FOUND),
    CONFLICT("ERP-0005", "Resource conflict", HttpStatus.CONFLICT),
    METHOD_NOT_ALLOWED("ERP-0006", "Method not allowed", HttpStatus.METHOD_NOT_ALLOWED),
    UNSUPPORTED_MEDIA_TYPE("ERP-0007", "Unsupported media type", HttpStatus.UNSUPPORTED_MEDIA_TYPE),

    // Security / IAM
    UNAUTHORIZED("ERP-1001", "Unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("ERP-1002", "Forbidden", HttpStatus.FORBIDDEN),
    INVALID_TOKEN("ERP-1003", "Invalid token", HttpStatus.UNAUTHORIZED),
    EXPIRED_TOKEN("ERP-1004", "Expired token", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS("ERP-1005", "Invalid credentials", HttpStatus.UNAUTHORIZED),
    ACCOUNT_LOCKED("ERP-1006", "Account is locked", HttpStatus.UNAUTHORIZED),
    ACCOUNT_INACTIVE("ERP-1007", "Account is inactive", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID("ERP-1008", "Refresh token is invalid", HttpStatus.UNAUTHORIZED),
    RATE_LIMIT_EXCEEDED("ERP-1009", "Too many requests", HttpStatus.TOO_MANY_REQUESTS),
    TENANT_MISMATCH("ERP-1010", "Tenant mismatch", HttpStatus.FORBIDDEN),

    // Business foundation
    BUSINESS_RULE_VIOLATION("ERP-2001", "Business rule violation", HttpStatus.UNPROCESSABLE_ENTITY),
    DUPLICATE_RESOURCE("ERP-2002", "Duplicate resource", HttpStatus.CONFLICT),
    RESOURCE_INACTIVE("ERP-2003", "Resource is inactive", HttpStatus.CONFLICT),
    RESOURCE_DELETED("ERP-2004", "Resource is deleted", HttpStatus.GONE);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;
}
