package com.airline.management.util;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.pojo.res.ErrorResponsePojo;
import java.util.Map;

/**
 * Utility for building standardized API error payloads.
 */
public final class ErrorUtil {

    private ErrorUtil() {
    }

    public static ErrorResponsePojo buildErrorResponse(
            ErrorCodeEnum errorCode,
            String message,
            String path,
            Map<String, String> fieldErrors) {
        ErrorResponsePojo response = new ErrorResponsePojo();
        response.setErrorCode(errorCode.getCode());
        response.setMessage(CommonUtil.isBlank(message) ? errorCode.getDefaultMessage() : message);
        response.setPath(path);
        response.setFieldErrors(fieldErrors);
        return response;
    }
}
