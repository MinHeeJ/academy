package kr.ac.knue.evaluation.common.api;

public record ApiResponse<T>(String canonical_id, String source_id, boolean success, T data, ApiError error, String requestId) {
    public static <T> ApiResponse<T> ok(String canonicalId, String sourceId, T data, String requestId) {
        return new ApiResponse<>(canonicalId, sourceId, true, data, null, requestId);
    }
    public static <T> ApiResponse<T> fail(String canonicalId, String sourceId, String code, String message, String requestId) {
        return new ApiResponse<>(canonicalId, sourceId, false, null, new ApiError(code, message), requestId);
    }
}
