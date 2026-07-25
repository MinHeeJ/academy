package kr.ac.knue.cms.catalog;

import kr.ac.knue.cms.common.ForbiddenException;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {
    public void verify(String path, String role) {
        String effectiveRole = role == null || role.isBlank() ? "R09" : role;
        boolean adminOnly = path.startsWith("/api/admin/") || path.startsWith("/api/privacy/") || path.startsWith("/api/security/") || path.startsWith("/api/audit/") || path.startsWith("/api/batches/");
        if (adminOnly && !"R09".equals(effectiveRole)) {
            throw new ForbiddenException("권한이 없습니다. 현재 role=" + effectiveRole + ", 필요 role=R09");
        }
    }
}
