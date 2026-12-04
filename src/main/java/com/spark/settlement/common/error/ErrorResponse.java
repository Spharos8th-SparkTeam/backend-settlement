package com.spark.settlement.common.error;

public record ErrorResponse(int status, int code, String message) {

    public static ErrorResponse from(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.getHttpStatus().value(), errorCode.getCode(), errorCode.getMessage());
    }
}
