package kr.ac.knue.cms.common.config;

import java.util.UUID;
import java.util.regex.Pattern;

final class RequestIdValidator {
    private static final Pattern SAFE_REQUEST_ID = Pattern.compile("[A-Za-z0-9._~-]{1,64}");

    private RequestIdValidator() {
    }

    static String newServerRequestId() {
        return UUID.randomUUID().toString();
    }

    static String fromTrustedAttribute(Object candidate) {
        if (candidate instanceof String requestId && SAFE_REQUEST_ID.matcher(requestId).matches()) {
            return requestId;
        }
        return newServerRequestId();
    }
}
