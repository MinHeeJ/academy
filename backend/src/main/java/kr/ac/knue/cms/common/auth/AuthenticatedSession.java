package kr.ac.knue.cms.common.auth;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AuthenticatedSession(UUID sessionId, OffsetDateTime expiresAt, Map<String, Object> principal) {
}
