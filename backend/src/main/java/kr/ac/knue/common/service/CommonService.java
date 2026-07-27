package kr.ac.knue.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import kr.ac.knue.common.api.CommandRequest;
import kr.ac.knue.common.api.PageResponse;
import kr.ac.knue.common.persistence.CommonMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommonService {
    private final CommonMapper mapper;
    private final ObjectMapper objectMapper;

    public CommonService(CommonMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public PageResponse list(String resource, String keyword, int page, int size) {
        ResourceCatalog.ResourceSpec spec = ResourceCatalog.require(resource);
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(0, page);
        var items = mapper.selectPage(spec.tableName(), spec.columns(), spec.searchColumns(), blankToNull(keyword), safeSize, safePage * safeSize);
        long total = mapper.countRows(spec.tableName(), spec.searchColumns(), blankToNull(keyword));
        return new PageResponse(items, safePage, safeSize, total);
    }

    @Transactional
    public Map<String, Object> handle(String action, String id, CommandRequest request, String requestId) {
        if (request.values().isEmpty()) {
            throw new IllegalArgumentException("요청 값은 비어 있을 수 없습니다");
        }
        Map<String, Object> v = request.values();
        switch (action) {
            case "updateUserAccount" -> mapper.updateUser(id, value(v, "enabled", "true"), value(v, "roleCodes", null));
            case "upsertOrganization" -> mapper.upsertOrganization(id, value(v, "parentOrgCode", null), required(v, "orgName"), value(v, "orgType", "DEPARTMENT"), required(v, "effectiveFrom"), value(v, "effectiveTo", null));
            case "saveAppointment" -> mapper.insertAppointment(required(v, "userId"), required(v, "orgCode"), required(v, "appointmentCode"), required(v, "effectiveFrom"), value(v, "effectiveTo", null));
            case "updateRole" -> mapper.updateRole(id, value(v, "roleName", null), value(v, "purpose", null), value(v, "grantCriteria", null), required(v, "dataScope"));
            case "assignUserRole" -> mapper.assignRole(required(v, "userId"), required(v, "roleCode"), required(v, "approvedBy"), required(v, "validFrom"), value(v, "validTo", null));
            case "revokeUserRole" -> mapper.revokeRole(id, request.reason());
            case "savePermissions" -> mapper.savePermission(required(v, "roleCode"), required(v, "menuId"), value(v, "canRead", "false"), value(v, "canCreate", "false"), value(v, "canUpdate", "false"), value(v, "canDelete", "false"), value(v, "canExcel", "false"));
            case "updateMenu" -> mapper.upsertMenu(id, value(v, "parentMenuId", null), required(v, "menuName"), value(v, "screenId", id), value(v, "url", null), value(v, "icon", null), value(v, "businessArea", "COMMON"), value(v, "displayOrder", "100"), value(v, "active", "true"));
            case "createCodeGroup" -> mapper.upsertCodeGroup(required(v, "groupId"), required(v, "groupName"), value(v, "description", null), required(v, "ownerDepartment"));
            case "updateCodeDetail" -> mapper.upsertCodeDetail(required(v, "groupId"), id, required(v, "codeName"), value(v, "parentCodeValue", null), value(v, "sortOrder", "100"), value(v, "extraAttributes", "{}"), value(v, "active", "true"), required(v, "effectiveFrom"), value(v, "effectiveTo", null));
            case "updateSetting" -> mapper.upsertSetting(id, required(v, "settingValue"), value(v, "settingType", "STRING"), value(v, "description", null));
            case "updateBaseYear" -> mapper.upsertBaseYear(id, value(v, "defaultSearchYear", "false"), value(v, "currentYear", "false"), value(v, "copyStatus", "READY"));
            case "updateFilePolicy" -> mapper.upsertFilePolicy(id, required(v, "maxSizeMb"), required(v, "maxFileCount"), required(v, "allowedExtensions"), value(v, "malwareScanRequired", "true"));
            case "uploadAttachment" -> mapper.insertAttachment(required(v, "businessCode"), required(v, "businessKey"), required(v, "originalName"), value(v, "contentType", "application/octet-stream"), required(v, "fileSize"), "uploads/" + UUID.randomUUID());
            case "deleteAttachment" -> mapper.deleteAttachment(id, request.reason());
            case "createExcelTemplate" -> mapper.insertExcelTemplate(required(v, "templateCode"), required(v, "templateName"), value(v, "versionNo", "1"), required(v, "requiredColumns"), required(v, "effectiveFrom"));
            case "uploadExcel" -> mapper.insertExcelUpload(required(v, "templateCode"), required(v, "originalName"), value(v, "errorRows", "0").equals("0") ? "VALIDATED" : "REJECTED", required(v, "totalRows"), value(v, "errorRows", "0"), value(v, "errorSummary", null));
            case "createExcelDownload" -> mapper.insertExcelDownload(required(v, "downloadType"), required(v, "fileName"), value(v, "criteriaJson", "{}"));
            case "updatePrivacyPolicy" -> mapper.upsertPrivacyPolicy(id, required(v, "privacyGrade"), required(v, "maskingRule"), value(v, "encryptionRequired", "false"), value(v, "auditRequired", "true"));
            case "terminateSession" -> mapper.terminateSession(id, required(v, "reason"));
            case "updateBatchDefinition" -> mapper.upsertBatchDefinition(id, required(v, "batchName"), value(v, "cronExpression", null), value(v, "enabled", "false"), value(v, "description", null));
            case "startBatchRun" -> mapper.insertBatchRun(required(v, "batchId"));
            case "stopBatchRun" -> mapper.updateBatchRunStatus(id, "STOPPED", required(v, "reason"));
            case "retryBatchRun" -> mapper.retryBatchRun(id);
            case "syncKorusSnapshots" -> audit("system", action, "korus_faculty_snapshot", "manual", Map.of("sync", "requested"), request.reason(), requestId);
            default -> throw new IllegalArgumentException("지원하지 않는 처리입니다: " + action);
        }
        audit("admin", action, action, id == null ? "new" : id, v, request.reason(), requestId);
        return Map.of("action", action, "id", id == null ? "created" : id, "accepted", true);
    }

    void audit(String actorId, String action, String targetType, String targetId, Object after, String reason, String requestId) {
        try {
            mapper.insertAudit(actorId, action, targetType, targetId, "{}", objectMapper.writeValueAsString(after), reason, requestId);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("감사 로그 직렬화에 실패했습니다");
        }
    }

    private static String required(Map<String, Object> values, String key) {
        String value = value(values, key, null);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(key + " 값은 필수입니다");
        }
        return value;
    }

    private static String value(Map<String, Object> values, String key, String defaultValue) {
        Object raw = values.get(key);
        return raw == null ? defaultValue : String.valueOf(raw);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
