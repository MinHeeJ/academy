package kr.ac.knue.evaluation.common.support;

import java.util.UUID;
import org.springframework.util.StringUtils;

public final class RequestIds {
    private RequestIds() {
    }
    public static String resolve(String requestId) {
        return StringUtils.hasText(requestId) ? requestId : "req-" + UUID.randomUUID();
    }
}
