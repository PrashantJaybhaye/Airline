package com.airline.management.constant;

import org.springframework.http.HttpStatus;

/**
 * Centralized error codes mapped to HTTP status codes and default messages.
 */
public enum ErrorCodeEnum {

    INVALID_CREDENTIALS("AUTH_401", HttpStatus.UNAUTHORIZED, "Invalid username or password"),
    CUSTOMER_NOT_FOUND("CUST_404", HttpStatus.NOT_FOUND, "Customer not found for the given Aadhar"),
    DUPLICATE_CUSTOMER("CUST_409", HttpStatus.CONFLICT, "Customer with this Aadhar already exists"),
    FLIGHT_NOT_FOUND("FLIGHT_404", HttpStatus.NOT_FOUND, "No matching flight found"),
    DUPLICATE_FLIGHT("FLIGHT_409", HttpStatus.CONFLICT, "Flight with this code already exists"),
    RESERVATION_NOT_FOUND("RES_404", HttpStatus.NOT_FOUND, "No reservation found for the given PNR"),
    CANCELLATION_NOT_FOUND("CANCEL_404", HttpStatus.NOT_FOUND, "No cancellation record found for the given PNR"),
    INVALID_LOOKUP_TYPE("LOOKUP_400", HttpStatus.BAD_REQUEST, "Unsupported lookup type"),
    VALIDATION_ERROR("REQ_400", HttpStatus.BAD_REQUEST, "Request validation failed"),
    DATABASE_ERROR("DB_500", HttpStatus.INTERNAL_SERVER_ERROR, "Database operation failed"),
    INTERNAL_ERROR("SYS_500", HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected internal server error");

    private final String code;
    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCodeEnum(String code, HttpStatus httpStatus, String defaultMessage) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
