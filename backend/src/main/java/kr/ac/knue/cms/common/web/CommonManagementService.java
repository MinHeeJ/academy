package kr.ac.knue.cms.common.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.ac.knue.cms.common.api.BusinessException;
import kr.ac.knue.cms.common.api.MutationResult;
import kr.ac.knue.cms.common.api.PageMeta;
import kr.ac.knue.cms.common.api.PagedResult;
import kr.ac.knue.cms.common.audit.AuditService;
import kr.ac.knue.cms.common.domain.CommonRecord;
import kr.ac.knue.cms.common.domain.RoleRow;
import kr.ac.knue.cms.common.domain.UserRow;
import kr.ac.knue.cms.common.mapper.CommonRecordMapper;
import kr.ac.knue.cms.common.mapper.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CommonManagementService {
    private final UserMapper userMapper;
    private final CommonRecordMapper recordMapper;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public CommonManagementService(UserMapper userMapper, CommonRecordMapper recordMapper, AuditService auditService, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.recordMapper = recordMapper;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    public PagedResult<Map<String, Object>> users(int page, int size, String keyword, String filter) {
        Map<String, Object> params = pageParams(page, size);
        putIfPresent(params, "keyword", keyword);
        if ("사용".equals(filter) || "true".equalsIgnoreCase(filter)) {
            params.put("systemEnabled", true);
        } else if ("미사용".equals(filter) || "false".equalsIgnoreCase(filter)) {
            params.put("systemEnabled", false);
        }
        List<Map<String, Object>> rows = userMapper.select(params).stream().map(this::userMap).toList();
        return new PagedResult<>(rows, pageMeta(page, size, userMapper.count(params)));
    }

    public PagedResult<Map<String, Object>> roles(int page, int size) {
        List<Map<String, Object>> rows = userMapper.roles().stream().map(this::roleMap).toList();
        return new PagedResult<>(rows, pageMeta(page, size, rows.size()));
    }

    public PagedResult<Map<String, Object>> records(String resourceType, int page, int size, String keyword, String filter) {
        Map<String, Object> params = pageParams(page, size);
        params.put("resourceType", resourceType);
        putIfPresent(params, "keyword", keyword);
        putIfPresent(params, "status", normalizeStatus(filter));
        List<Map<String, Object>> rows = recordMapper.select(params).stream().map(this::recordMap).toList();
        return new PagedResult<>(rows, pageMeta(page, size, recordMapper.count(params)));
    }

    @Transactional
    public MutationResult updateUserSystemUse(UUID userId, boolean enabled, String actor, String requestId) {
        int updated = userMapper.updateSystemUse(userId, enabled, actor);
        if (updated == 0) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", "사용자를 찾을 수 없습니다.");
        }
        auditService.record(requestId, actor, "UPDATE_SYSTEM_USE", "app_users", userId.toString(), "SUCCESS");
        return new MutationResult(userId.toString(), "UPDATED", OffsetDateTime.now());
    }

    @Transactional
    public MutationResult updateRole(String roleCode, Map<String, Object> body, String actor, String requestId) {
        int updated = userMapper.updateRole(roleCode, text(body, "roleName"), text(body, "purpose"), text(body, "defaultScope"), text(body, "grantPolicy"));
        if (updated == 0) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", "역할을 찾을 수 없습니다.");
        }
        auditService.record(requestId, actor, "UPDATE_ROLE", "roles", roleCode, "SUCCESS");
        return new MutationResult(roleCode, "UPDATED", OffsetDateTime.now());
    }

    @Transactional
    public MutationResult saveRecord(String resourceType, Map<String, Object> body, String actor, String requestId) {
        String businessKey = requiredKey(body);
        String title = text(body, "title");
        if (title.isBlank()) {
            title = businessKey;
        }
        String status = text(body, "status").isBlank() ? "ACTIVE" : text(body, "status");
        String versionStatus = text(body, "versionStatus").isBlank() ? "DRAFT" : text(body, "versionStatus");
        validateStateTransitionObligations(resourceType, body, versionStatus);
        String payload = json(body);
        recordMapper.upsert(UUID.randomUUID(), resourceType, businessKey, title, status, 100, payload, versionStatus, actor);
        auditService.record(requestId, actor, "SAVE_RECORD", resourceType, businessKey, "SUCCESS");
        return new MutationResult(businessKey, "SAVED", OffsetDateTime.now());
    }

    @Transactional
    public MutationResult patchRecord(String resourceType, String key, Map<String, Object> body, String actor, String requestId) {
        int updated = recordMapper.updatePayload(resourceType, key, text(body, "title"), text(body, "status"), json(body), actor);
        if (updated == 0) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", "대상 기준정보를 찾을 수 없습니다.");
        }
        auditService.record(requestId, actor, "PATCH_RECORD", resourceType, key, "SUCCESS");
        return new MutationResult(key, "UPDATED", OffsetDateTime.now());
    }

    private void validateStateTransitionObligations(String resourceType, Map<String, Object> body, String versionStatus) {
        if ("status-codes".equals(resourceType)) {
            String stateCode = text(body, "stateCode");
            if (!stateCode.isBlank() && !isAllowedStateCode(stateCode)) {
                throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "INVALID_STATE_CODE", "허용되지 않은 상태코드입니다.");
            }
            if ("CONFIRMED".equals(versionStatus)) {
                throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "CONFIRMED_DIRECT_WRITE_DENIED", "CONFIRMED 상태정의는 새 DRAFT version으로만 변경할 수 있습니다.");
            }
        }
        if ("state-transitions".equals(resourceType)) {
            String fromState = text(body, "fromState");
            String toState = text(body, "toState");
            String trigger = text(body, "trigger");
            if (!isAllowedStateTransition(fromState, toState, trigger)) {
                throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "INVALID_STATE_TRANSITION", "허용되지 않은 상태 전이입니다.");
            }
        }
    }

    private boolean isAllowedStateCode(String stateCode) {
        return "DRAFT".equals(stateCode) || "CONFIRMED".equals(stateCode) || "DISCARDED".equals(stateCode);
    }

    private boolean isAllowedStateTransition(String fromState, String toState, String trigger) {
        return ("DRAFT".equals(fromState) && "CONFIRMED".equals(toState) && "confirm".equals(trigger))
                || ("CONFIRMED".equals(fromState) && "DRAFT".equals(toState) && "create-next-version".equals(trigger))
                || ("DRAFT".equals(fromState) && "DISCARDED".equals(toState) && "discard".equals(trigger));
    }

    private Map<String, Object> pageParams(int page, int size) {
        int normalizedSize = size == 50 || size == 100 ? size : 20;
        return new LinkedHashMap<>(Map.of("page", Math.max(page, 0), "size", normalizedSize, "offset", Math.max(page, 0) * normalizedSize));
    }

    private PageMeta pageMeta(int page, int size, long total) {
        int normalizedSize = size == 50 || size == 100 ? size : 20;
        return new PageMeta(Math.max(page, 0), normalizedSize, total, (int) Math.ceil((double) total / normalizedSize));
    }

    private Map<String, Object> userMap(UserRow row) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("userId", row.userId());
        map.put("employeeNo", row.employeeNo());
        map.put("loginId", row.loginId());
        map.put("fullName", row.fullName());
        map.put("departmentName", row.departmentName());
        map.put("positionName", row.positionName());
        map.put("employmentStatus", row.employmentStatus());
        map.put("systemEnabled", row.systemEnabled());
        map.put("retiredOn", row.retiredOn());
        map.put("lastSyncedAt", row.lastSyncedAt());
        map.put("roles", row.roles());
        return map;
    }

    private Map<String, Object> roleMap(RoleRow row) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("roleCode", row.roleCode());
        map.put("roleName", row.roleName());
        map.put("purpose", row.purpose());
        map.put("defaultScope", row.defaultScope());
        map.put("grantPolicy", row.grantPolicy());
        return map;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> recordMap(CommonRecord row) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", row.recordId());
        map.put("resourceType", row.resourceType());
        map.put("businessKey", row.businessKey());
        map.put("title", row.title());
        map.put("status", row.status());
        map.put("effectiveFrom", row.effectiveFrom());
        map.put("effectiveTo", row.effectiveTo());
        map.put("sortOrder", row.sortOrder());
        map.put("versionStatus", row.versionStatus());
        map.put("updatedAt", row.updatedAt());
        try {
            map.putAll(objectMapper.readValue(row.payload(), Map.class));
        } catch (JsonProcessingException ignored) {
            map.put("payload", row.payload());
        }
        return map;
    }

    private void putIfPresent(Map<String, Object> params, String key, String value) {
        if (value != null && !value.isBlank()) {
            params.put(key, value);
        }
    }

    private String normalizeStatus(String filter) {
        if ("사용".equals(filter)) {
            return "ACTIVE";
        }
        if ("미사용".equals(filter)) {
            return "INACTIVE";
        }
        return filter;
    }

    private String requiredKey(Map<String, Object> body) {
        String key = text(body, "businessKey");
        if (key.isBlank()) {
            key = text(body, "codeValue");
        }
        if (key.isBlank()) {
            key = text(body, "screenId");
        }
        if (key.isBlank()) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_ERROR", "businessKey 또는 식별값은 필수입니다.");
        }
        return key;
    }

    private String text(Map<String, Object> body, String key) {
        Object value = body.get(key);
        return value == null ? "" : value.toString();
    }

    private String json(Map<String, Object> body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_JSON", "요청 본문을 처리할 수 없습니다.");
        }
    }
}
