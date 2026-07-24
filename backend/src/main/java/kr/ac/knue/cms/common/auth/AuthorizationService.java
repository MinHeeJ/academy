package kr.ac.knue.cms.common.auth;

import kr.ac.knue.cms.common.api.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthorizationService {
    public void requireAny(String currentRole, String... allowedRoles) {
        Set<String> allowed = Set.of(allowedRoles);
        if (!allowed.contains(currentRole)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "PERMISSION_DENIED", "해당 기능을 사용할 권한이 없습니다.");
        }
    }
}
