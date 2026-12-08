package com.airline.management.exception;

import com.airline.management.constant.ErrorCodeEnum;

/**
 * Custom application runtime exception carrying an ErrorCodeEnum.
 */
public class AirlineException extends RuntimeException {

    private final ErrorCodeEnum errorCode;

    public AirlineException(ErrorCodeEnum errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public AirlineException(ErrorCodeEnum errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCodeEnum getErrorCode() {
        return errorCode;
    }
}
