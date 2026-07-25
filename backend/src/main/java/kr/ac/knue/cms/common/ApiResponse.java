package kr.ac.knue.cms.common;

import java.time.OffsetDateTime;

public record ApiResponse<T>(boolean success, String requestId, T data, ApiError error, OffsetDateTime timestamp) {
    public static <T> ApiResponse<T> ok(String requestId, T data) {
        return new ApiResponse<>(true, requestId, data, null, OffsetDateTime.now());
    }

    public static ApiResponse<Void> fail(String requestId, String code, String message) {
        return new ApiResponse<>(false, requestId, null, new ApiError(code, message), OffsetDateTime.now());
    }
}
