package com.realestate.erp.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageConstants {

    public static final String SUCCESS = "Operation completed successfully";
    public static final String CREATED = "Resource created successfully";
    public static final String UPDATED = "Resource updated successfully";
    public static final String DELETED = "Resource deleted successfully";
    public static final String NOT_FOUND = "Requested resource was not found";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String UNAUTHORIZED = "Authentication is required";
    public static final String FORBIDDEN = "Access is denied";
    public static final String INTERNAL_ERROR = "An unexpected error occurred";
    public static final String CONFLICT = "Resource conflict detected";
}
