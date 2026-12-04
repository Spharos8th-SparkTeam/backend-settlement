package com.spark.settlement.common.error;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
        INTERNAL_SERVER_ERROR(500, 5000, "서버 오류가 발생했습니다."),
        NOT_AUTHORIZED_OTHER(403, 4300, "로그인 사용자와 요청 사용자가 다릅니다."),
        INVALID_INPUT(400, 4000, "요청 값이 올바르지 않습니다."),
        SETTLEMENT_NOT_FOUND(404, 4404, "정산 건을 찾을 수 없습니다.");

    private final HttpStatus httpStatus;
    private final int code;
    private final String message;

    ErrorCode(int status, int code, String message) {
        this.httpStatus = HttpStatus.valueOf(status);
        this.code = code;
        this.message = message;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
