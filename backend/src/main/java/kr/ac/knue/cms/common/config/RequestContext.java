package kr.ac.knue.cms.common.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class RequestContext {
    public String requestId(HttpServletRequest request) {
        String requestId = RequestIdHolder.current();
        if (requestId != null) {
            return RequestIdValidator.fromTrustedAttribute(requestId);
        }
        return RequestIdValidator.newServerRequestId();
    }

    public String actor(HttpServletRequest request) {
        String actor = request.getHeader("X-Actor");
        return actor == null || actor.isBlank() ? "admin" : actor;
    }

    public String role(HttpServletRequest request) {
        String role = request.getHeader("X-Role");
        return role == null || role.isBlank() ? "R09" : role;
    }
}
