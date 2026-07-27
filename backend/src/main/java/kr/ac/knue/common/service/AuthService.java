package kr.ac.knue.common.service;

import java.util.Map;
import java.util.UUID;
import kr.ac.knue.common.persistence.CommonMapper;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final CommonMapper mapper;
    private final Argon2PasswordEncoder passwordEncoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final BCryptPasswordEncoder bcryptPasswordEncoder = new BCryptPasswordEncoder();

    public AuthService(CommonMapper mapper) {
        this.mapper = mapper;
    }

    @Transactional
    public Map<String, Object> login(String userId, String password) {
        Map<String, Object> row = mapper.findLoginUser(userId);
        if (row == null || !Boolean.TRUE.equals(row.get("enabled"))) {
            throw new IllegalArgumentException("계정이 없거나 사용할 수 없습니다");
        }
        String hash = String.valueOf(row.get("password_hash"));
        boolean matches = hash.startsWith("$argon2") ? passwordEncoder.matches(password, hash) : bcryptPasswordEncoder.matches(password, hash);
        if (!matches) {
            throw new IllegalArgumentException("인증 정보가 올바르지 않습니다");
        }
        String sessionId = UUID.randomUUID().toString();
        mapper.insertSession(sessionId, userId);
        return Map.of("sessionId", sessionId, "userId", userId, "roleCode", "R09");
    }
}
