package kr.ac.knue.performance.common.domain;

import java.time.OffsetDateTime;

public record ApiResponse<T>(boolean success, String code, String message, T data, String requestId, OffsetDateTime timestamp) {
    public static <T> ApiResponse<T> ok(T data, String requestId) {
        return new ApiResponse<>(true, "OK", "정상 처리되었습니다.", data, requestId, OffsetDateTime.now());
    }
    public static <T> ApiResponse<T> error(String code, String message, String requestId) {
        return new ApiResponse<>(false, code, message, null, requestId, OffsetDateTime.now());
    }
}
