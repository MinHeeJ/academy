package kr.ac.knue.cms.common.audit;

import kr.ac.knue.cms.common.mapper.AuditMapper;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditMapper auditMapper;

    public AuditService(AuditMapper auditMapper) {
        this.auditMapper = auditMapper;
    }

    public void record(String requestId, String actor, String action, String targetType, String targetId, String result) {
        auditMapper.insert(requestId, actor, action, targetType, targetId, result, "{}");
    }
}
