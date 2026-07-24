package kr.ac.knue.cms.common.api;

public record ApiResponse<T>(boolean success, T data, ApiError error, String requestId) {
    public static <T> ApiResponse<T> ok(T data, String requestId) {
        return new ApiResponse<>(true, data, null, requestId);
    }

    public static ApiResponse<Void> fail(String code, String message, String requestId) {
        return new ApiResponse<>(false, null, new ApiError(code, message, requestId, java.util.Collections.emptyList()), requestId);
    }
}
