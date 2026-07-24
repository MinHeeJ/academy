package kr.ac.knue.cms.common.auth;

import kr.ac.knue.cms.common.api.BusinessException;
import kr.ac.knue.cms.common.domain.UserRow;
import kr.ac.knue.cms.common.mapper.SessionMapper;
import kr.ac.knue.cms.common.mapper.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthenticationService {
    private final UserMapper userMapper;
    private final SessionMapper sessionMapper;

    public AuthenticationService(UserMapper userMapper, SessionMapper sessionMapper) {
        this.userMapper = userMapper;
        this.sessionMapper = sessionMapper;
    }

    @Transactional
    public AuthenticatedSession login(String loginId, String password) {
        if (loginId == null || loginId.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_ERROR", "아이디와 비밀번호를 입력해 주세요.");
        }
        UserRow user = userMapper.findByLoginId(loginId)
                .filter(UserRow::systemEnabled)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "AUTH_FAILED", "로그인 정보를 확인해 주세요."));
        UUID sessionId = UUID.randomUUID();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusHours(2);
        sessionMapper.insert(sessionId, user.userId(), expiresAt);
        Map<String, Object> principal = Map.of(
                "loginId", user.loginId(),
                "fullName", user.fullName(),
                "roles", user.roles()
        );
        return new AuthenticatedSession(sessionId, expiresAt, principal);
    }
}
