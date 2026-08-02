package com.realestate.erp.exception;

import com.realestate.erp.enums.ErrorCode;

public class DuplicateResourceException extends BaseException {

    public DuplicateResourceException(String message) {
        super(ErrorCode.DUPLICATE_RESOURCE, message);
    }

    public DuplicateResourceException(String resourceName, String field, Object value) {
        super(ErrorCode.DUPLICATE_RESOURCE,
                "%s already exists with %s: %s".formatted(resourceName, field, value));
    }
}
