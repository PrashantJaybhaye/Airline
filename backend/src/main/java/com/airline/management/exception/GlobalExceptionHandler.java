package com.airline.management.exception;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.pojo.res.ErrorResponsePojo;
import com.airline.management.util.ErrorUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centralized REST exception handler across all controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AirlineException.class)
    public ResponseEntity<ErrorResponsePojo> handleAirlineException(
            AirlineException ex,
            HttpServletRequest request) {
        ErrorCodeEnum code = ex.getErrorCode();
        ErrorResponsePojo body = ErrorUtil.buildErrorResponse(
                code, ex.getMessage(), request.getRequestURI(), null);
        return ResponseEntity.status(code.getHttpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponsePojo> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        ErrorCodeEnum code = ErrorCodeEnum.VALIDATION_ERROR;
        ErrorResponsePojo body = ErrorUtil.buildErrorResponse(
                code, code.getDefaultMessage(), request.getRequestURI(), fieldErrors);
        return ResponseEntity.status(code.getHttpStatus()).body(body);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponsePojo> handleDataAccessException(
            DataAccessException ex,
            HttpServletRequest request) {
        ErrorCodeEnum code = ErrorCodeEnum.DATABASE_ERROR;
        ErrorResponsePojo body = ErrorUtil.buildErrorResponse(
                code, "Database error: " + ex.getMostSpecificCause().getMessage(), request.getRequestURI(), null);
        return ResponseEntity.status(code.getHttpStatus()).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponsePojo> handleGenericException(
            Exception ex,
            HttpServletRequest request) {
        ErrorCodeEnum code = ErrorCodeEnum.INTERNAL_ERROR;
        ErrorResponsePojo body = ErrorUtil.buildErrorResponse(
                code, ex.getMessage(), request.getRequestURI(), null);
        return ResponseEntity.status(code.getHttpStatus()).body(body);
    }
}
