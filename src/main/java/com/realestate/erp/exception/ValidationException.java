package com.realestate.erp.exception;

import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.response.ErrorDetail;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends BaseException {

    private final List<ErrorDetail> details;

    public ValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.details = List.of();
    }

    public ValidationException(String message, List<ErrorDetail> details) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.details = details == null ? List.of() : List.copyOf(details);
    }
}
