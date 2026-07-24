package kr.ac.knue.cms.common.api;

import java.util.List;

public record ApiError(String code, String message, String requestId, List<FieldErrorDetail> fieldErrors) {
    public record FieldErrorDetail(String field, String reason) {
    }
}
