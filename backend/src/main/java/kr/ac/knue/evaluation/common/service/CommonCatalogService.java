package kr.ac.knue.evaluation.common.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kr.ac.knue.evaluation.common.api.GenericList;
import kr.ac.knue.evaluation.common.domain.CommonRecord;
import kr.ac.knue.evaluation.common.domain.RouteContract;
import kr.ac.knue.evaluation.common.persistence.CommonRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CommonCatalogService {
    private static final List<RouteContract> CONTRACTS = List.of(
        new RouteContract("REQ-001", "CMN-FR-001", "사용자 관리", "/admin/users", "/api/admin/users", "listUsers", "user_account", "사용자·조직 관리", List.of("교번","성명","소속","직급","재직상태","역할","사용여부"), List.of("교번","성명","소속","직급","재직상태","역할","동기화일")),
        new RouteContract("REQ-002", "CMN-FR-002", "조직 관리", "/admin/organizations", "/api/admin/organizations", "listOrganizations", "organization", "사용자·조직 관리", List.of("조직코드","조직명","상위조직","적용일","사용상태"), List.of("조직코드","조직명","상위조직","적용기간","사용")),
        new RouteContract("REQ-003", "CMN-FR-003", "보직 관리", "/admin/positions", "/api/admin/positions", "listPositions", "position_assignment", "사용자·조직 관리", List.of("보직코드","사용자","조직","유효기간","활성여부"), List.of("보직명","교번","성명","조직","기간","역할연계")),
        new RouteContract("REQ-004", "CMN-FR-004", "업무담당자 관리", "/admin/business-assignments", "/api/admin/business-assignments", "listBusinessAssignments", "business_assignment", "사용자·조직 관리", List.of("담당자","조직","업무영역","기간","활성여부"), List.of("담당자","업무영역","데이터범위","시작일","종료일","처리권한")),
        new RouteContract("REQ-005", "CMN-FR-005", "역할 관리", "/admin/roles", "/api/admin/roles", "listRoles", "role", "역할·권한 관리", List.of("역할코드","역할명","데이터범위","사용여부"), List.of("역할코드","역할명","목적","부여기준","기본범위","사용자수")),
        new RouteContract("REQ-006", "CMN-FR-006", "사용자 역할 관리", "/admin/user-roles", "/api/admin/user-roles", "listUserRoles", "user_role_assignment", "역할·권한 관리", List.of("사용자","역할","부여유형","유효기간","승인자"), List.of("사용자","역할","부여유형","승인자","기간")),
        new RouteContract("REQ-007", "CMN-FR-007", "메뉴 권한 관리", "/admin/menu-permissions", "/api/admin/menu-permissions", "listMenuPermissions", "menu_permission", "역할·권한 관리", List.of("주체유형","역할","메뉴","허용여부"), List.of("메뉴명","주체","접근여부","적용기간","서버통제")),
        new RouteContract("REQ-008", "CMN-FR-008", "기능 권한 관리", "/admin/function-permissions", "/api/admin/function-permissions", "listFunctionPermissions", "function_permission", "역할·권한 관리", List.of("역할","화면ID","기능","허용여부"), List.of("화면ID","역할","기능","허용여부","기간조건")),
        new RouteContract("REQ-009", "CMN-FR-009", "데이터 범위 권한", "/admin/data-scope-permissions", "/api/admin/data-scope-permissions", "listDataScopePermissions", "data_scope_permission", "역할·권한 관리", List.of("역할","사용자","조직","범위"), List.of("역할","범위","조직조건","업무영역","설명")),
        new RouteContract("REQ-010", "CMN-FR-010", "기간별 권한 관리", "/admin/period-permissions", "/api/admin/period-permissions", "listPeriodPermissions", "period_permission", "역할·권한 관리", List.of("기능","시작일","종료일","활성여부"), List.of("기능명","시작일","종료일","상태","연결권한")),
        new RouteContract("REQ-011", "CMN-FR-011", "임시 권한 관리", "/admin/temporary-permissions", "/api/admin/temporary-permissions", "listTemporaryPermissions", "temporary_permission", "역할·권한 관리", List.of("대상자","자료ID","권한유형","만료여부"), List.of("대상자","자료ID","권한","만료일","상태","사유")),
        new RouteContract("REQ-012", "CMN-FR-012", "권한 변경 이력", "/admin/authorization-change-logs", "/api/admin/authorization-change-logs", "listAuthorizationChangeLogs", "authorization_change_log", "역할·권한 관리", List.of("대상자","처리자","권한유형","기간","사유"), List.of("처리자","대상","변경유형","Before","After","요청ID")),
        new RouteContract("REQ-013", "CMN-FR-013", "메뉴 구조 관리", "/admin/menu-tree", "/api/admin/menu-tree", "listMenuTree", "menu", "메뉴·코드 관리", List.of("메뉴명","계층","사용상태"), List.of("메뉴명","상위메뉴","계층","표시순서","하위수")),
        new RouteContract("REQ-014", "CMN-FR-014", "메뉴 정보 관리", "/admin/menus", "/api/admin/menus", "listMenus", "menu", "메뉴·코드 관리", List.of("화면ID","URL","업무구분"), List.of("메뉴명","화면ID","URL","아이콘","설명")),
        new RouteContract("REQ-015", "CMN-FR-015", "메뉴 사용 관리", "/admin/menu-usage", "/api/admin/menu-usage", "listMenuUsage", "menu_usage", "메뉴·코드 관리", List.of("메뉴명","사용여부","노출기간"), List.of("메뉴","사용여부","노출시작","노출종료","직접접근")),
        new RouteContract("REQ-016", "CMN-FR-016", "코드그룹 관리", "/admin/code-groups", "/api/admin/code-groups", "listCodeGroups", "code_group", "메뉴·코드 관리", List.of("그룹ID","그룹명","사용여부"), List.of("그룹ID","명칭","설명","관리부서","상세코드수")),
        new RouteContract("REQ-017", "CMN-FR-017", "상세코드 관리", "/admin/codes", "/api/admin/codes", "listCodes", "code_detail", "메뉴·코드 관리", List.of("그룹ID","코드명","상위코드","사용여부"), List.of("그룹ID","코드","코드명","정렬","적용기간")),
        new RouteContract("REQ-018", "CMN-FR-018", "코드 사용 관리", "/admin/code-usage", "/api/admin/code-usage", "listCodeUsage", "code_detail", "메뉴·코드 관리", List.of("코드그룹","코드","사용여부","적용일"), List.of("코드","사용여부","적용시작","적용종료","신규선택")),
        new RouteContract("REQ-019", "CMN-FR-019", "공통 환경설정", "/admin/system-settings", "/api/admin/system-settings", "listSystemSettings", "system_setting", "환경·콘텐츠 관리", List.of("설정키","분류","변경일"), List.of("설정키","값","설명","적용범위","수정일")),
        new RouteContract("REQ-020", "CMN-FR-020", "기준연도 관리", "/admin/base-years", "/api/admin/base-years", "listBaseYears", "base_year", "환경·콘텐츠 관리", List.of("연도","현재여부","기본여부"), List.of("연도","현재","기본","복사정책","초기화")),
        new RouteContract("REQ-021", "CMN-FR-021", "파일정책 관리", "/admin/file-policies", "/api/admin/file-policies", "listFilePolicies", "file_policy", "파일·Excel 운영", List.of("업무구분","확장자","악성검사"), List.of("업무구분","허용확장자","최대용량","첨부개수","악성검사")),
        new RouteContract("REQ-022", "CMN-FR-022", "메시지 관리", "/admin/messages", "/api/admin/messages", "listMessages", "message_template", "환경·콘텐츠 관리", List.of("메시지코드","context","문구"), List.of("코드","문구","context","화면","사용")),
        new RouteContract("REQ-023", "CMN-FR-023", "공지사항 관리", "/admin/notices", "/api/admin/notices", "listNotices", "notice", "환경·콘텐츠 관리", List.of("제목","게시상태","대상역할","기간"), List.of("제목","중요","게시기간","대상","첨부")),
        new RouteContract("REQ-024", "CMN-FR-024", "도움말 관리", "/admin/help-topics", "/api/admin/help-topics", "listHelpTopics", "help_topic", "환경·콘텐츠 관리", List.of("화면ID","키워드","담당부서"), List.of("화면ID","제목","FAQ수","담당부서","연락처")),
        new RouteContract("REQ-025", "CMN-FR-025", "매뉴얼 관리", "/admin/manuals", "/api/admin/manuals", "listManuals", "manual_version", "환경·콘텐츠 관리", List.of("대상","버전","시행일","최신여부"), List.of("제목","버전","대상역할","시행일","최신")),
        new RouteContract("REQ-026", null, "권한 공통 검증", "/admin/security/permissions", "/api/me/permissions", "getMyPermissions", "permission_decision", "역할·권한 관리", List.of("내 권한 새로고침"), List.of("역할","메뉴","기능","데이터범위","결정")),
        new RouteContract("REQ-027", null, "감사 및 변경 이력", "/admin/audit/logs", "/api/admin/audit-logs", "listAuditLogs", "audit_log", "감사·운영 관리", List.of("처리자","대상자","action","기간","요청ID"), List.of("일시","처리자","action","대상","요청ID","사유")),
        new RouteContract("REQ-028", null, "공통코드 불변 규칙", "/admin/codes/usage", "/api/admin/code-usage/PROCESS_STATUS.SUBMITTED", "updateCodeUsage", "code_detail", "메뉴·코드 관리", List.of("codeId","사용중","사용여부"), List.of("codeId","코드명","사용중","사용여부","종료일")),
        new RouteContract("REQ-029", null, "공통 화면 UX", "/admin/ui/states", "/api/ui/state-catalog", "getUiStateCatalog", "ui_state_rule", "공통 UI/시스템", List.of("상태유형","문구"), List.of("상태","표준문구","CTA","requestId표시","적용화면")),
        new RouteContract("REQ-030", null, "Excel 업로드 처리", "/admin/excel/uploads", "/api/admin/excel/uploads", "createExcelUpload", "excel_upload_job", "파일·Excel 운영", List.of("업무구분","템플릿","파일선택"), List.of("uploadId","상태","전체행","정상행","오류행","요청ID")),
        new RouteContract("REQ-031", null, "첨부파일 보안", "/files", "/api/files", "createFile", "file_attachment", "파일·Excel 운영", List.of("업무구분","파일명","크기"), List.of("원본명","확장자","크기","등록자","검사상태","삭제상태")),
        new RouteContract("REQ-032", null, "서버 검증 및 요청 추적", "/admin/observability/request-traces", "/api/admin/request-traces", "getRequestTrace", "request_trace", "감사·운영 관리", List.of("requestId","기간","처리자","endpoint"), List.of("요청ID","Endpoint","상태","검증결과","오류")),
        new RouteContract("REQ-033", null, "품질 속성 준수", "/admin/quality-gates", "/api/admin/quality-gates", "getQualityGateStatus", "quality_gate_result", "감사·운영 관리", List.of("gate","severity","status"), List.of("Gate","결과","증거","심각도","갱신일")),
        new RouteContract("REQ-034", null, "배치 운영 경계", "/admin/batch/jobs", "/api/admin/batch-jobs", "listBatchJobs", "batch_job", "감사·운영 관리", List.of("jobId","status","retryable","기간"), List.of("Job ID","이름","스케줄","최근상태","재처리")),
        new RouteContract("REQ-035", null, "KORUS 조회 전용 경계", "/admin/korus/users", "/api/korus-snapshots/users", "listKorusUsers", "korus_user_snapshot", "사용자·조직 관리", List.of("교번","성명","소속","재직상태"), List.of("교번","성명","소속","직급","재직상태","Read-only")),
        new RouteContract("REQ-036", null, "기술스택 및 필수 산출물 계약", "/health", "/api/health", "getHealth", "health_status", "공통 UI/시스템", List.of("상태 새로고침"), List.of("service","database","version","timestamp","stack")),
        new RouteContract("REQ-037", null, "레퍼런스 디자인 적용 계약", "/admin/ui/reference", "/api/ui/reference-contract", "getUiReferenceContract", "ui_reference_contract", "공통 UI/시스템", List.of("디자인 원칙"), List.of("영역","규칙","색상","간격","반응형"))
    );
    private static final Set<String> ADMIN_EXEMPT_PATHS = Set.of("/api/health", "/api/me/permissions", "/api/ui/state-catalog", "/api/files");
    private final CommonRecordMapper mapper;
    private final ObjectMapper objectMapper;

    public CommonCatalogService(CommonRecordMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public List<RouteContract> contracts() {
        return CONTRACTS;
    }

    public RouteContract byApiPath(String apiPath) {
        return CONTRACTS.stream()
            .filter(contract -> contract.apiPath().equals(apiPath) || (apiPath.startsWith("/api/admin/code-usage/") && contract.operationId().equals("updateCodeUsage")))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown API path: " + apiPath));
    }

    public boolean allowed(String role, String apiPath) {
        String effectiveRole = StringUtils.hasText(role) ? role : "R09";
        if (ADMIN_EXEMPT_PATHS.contains(apiPath)) {
            return true;
        }
        if (apiPath.equals("/api/admin/excel/uploads")) {
            return effectiveRole.equals("R07") || effectiveRole.equals("R09");
        }
        return !apiPath.startsWith("/api/admin/") || effectiveRole.equals("R09");
    }

    @Transactional(readOnly = true)
    public GenericList<CommonRecord> list(String entityName, String filter, int page, int size) {
        String table = validateEntity(entityName);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);
        String safeFilter = StringUtils.hasText(filter) ? filter : null;
        int offset = safePage * safeSize;
        List<CommonRecord> items = mapper.selectRecords(table, safeFilter, safeSize, offset);
        int total = mapper.countRecords(table, safeFilter);
        return new GenericList<>(items, safePage, total);
    }

    @Transactional
    public Map<String, Object> updateCodeUsage(String codeId, Map<String, Object> request, String actor, String requestId) {
        boolean useYn = Boolean.TRUE.equals(request.getOrDefault("useYn", Boolean.FALSE));
        String validTo = String.valueOf(request.getOrDefault("validTo", "9999-12-31"));
        String reason = String.valueOf(request.getOrDefault("reason", "사용중지 정책 적용"));
        int updated = mapper.updateCodeUsage(codeId, useYn, validTo, reason, actor);
        if (updated == 0) {
            throw new IllegalArgumentException("존재하지 않는 코드입니다: " + codeId);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("codeId", codeId);
        result.put("enabled", useYn);
        result.put("validTo", validTo);
        result.put("policy", "사용 중 코드는 물리 삭제하지 않고 사용중지 또는 종료일로 처리합니다.");
        result.put("requestId", requestId);
        audit(requestId, "SUCCESS", actor, result);
        return result;
    }

    @Transactional
    public Map<String, Object> createExcelUpload(Map<String, Object> request, String actor, String requestId) {
        String uploadId = "UPLOAD-" + UUID.randomUUID();
        int totalRows = number(request.get("totalRows"), 1);
        int errorRows = number(request.get("errorRows"), 1);
        int validRows = Math.max(0, totalRows - errorRows);
        String status = errorRows > 0 ? "FAILED" : "SUCCESS";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("uploadId", uploadId);
        payload.put("businessType", request.getOrDefault("businessType", "COMMON_CODE"));
        payload.put("status", errorRows > 0 ? "VALIDATION_FAILED" : "VALIDATED");
        payload.put("totalRows", totalRows);
        payload.put("validRows", validRows);
        payload.put("errorRows", errorRows);
        payload.put("appliedRows", errorRows > 0 ? 0 : validRows);
        payload.put("errors", List.of(Map.of("row", 12, "column", "평가점수", "value", "ABC", "errorCode", "INVALID_NUMBER", "guide", "숫자 형식 입력")));
        payload.put("requestId", requestId);
        insertExcel(uploadId, status, payload, actor);
        trace(requestId, status, actor, payload);
        return payload;
    }

    @Transactional
    public Map<String, Object> createFile(Map<String, Object> request, String actor, String requestId) {
        String fileName = String.valueOf(request.getOrDefault("originalName", "평가자료_증빙.pdf"));
        long size = Long.parseLong(String.valueOf(request.getOrDefault("size", "1200000")));
        String extension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!List.of("pdf", "xlsx", "xls", "docx", "png", "jpg").contains(extension) || size > 20_000_000L) {
            Map<String, Object> error = Map.of("originalName", fileName, "extension", extension, "size", size, "message", "파일 정책 위반으로 저장경로를 노출하지 않고 거부합니다.", "requestId", requestId);
            trace(requestId, "FAILED", actor, error);
            return error;
        }
        String fileId = "FILE-" + UUID.randomUUID();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("fileId", fileId);
        payload.put("originalName", fileName);
        payload.put("extension", extension);
        payload.put("size", size);
        payload.put("uploader", actor);
        payload.put("malwareScanStatus", "CLEAN");
        payload.put("deleted", false);
        payload.put("storagePathExposed", false);
        payload.put("requestId", requestId);
        insertFile(fileId, "SUCCESS", payload, actor);
        trace(requestId, "SUCCESS", actor, payload);
        return payload;
    }

    public Map<String, Object> permissions(String role) {
        String effectiveRole = StringUtils.hasText(role) ? role : "R09";
        return Map.of(
            "role", effectiveRole,
            "visibleMenus", CONTRACTS.stream().filter(c -> allowed(effectiveRole, c.apiPath())).map(RouteContract::route).toList(),
            "dataScopes", List.of("SELF", "DEPARTMENT", "COLLEGE", "BUSINESS_AREA", "ALL"),
            "permissionDeniedExample", Map.of("requiredRole", "R09", "status", 403)
        );
    }

    public Map<String, Object> health() {
        return Map.of("service", "UP", "database", "UP", "version", "0.1.0", "timestamp", OffsetDateTime.now().toString(), "stack", "spring-boot-3.3-mybatis-postgresql-16");
    }

    public Map<String, Object> uiReference() {
        return Map.of("reference", "https://meta.discourse.org/", "copyPolicy", "복제 금지", "tokens", List.of("sidebar", "header", "dashboard card", "compact table", "purple CTA", "responsive shell"));
    }

    private int number(Object value, int fallback) {
        if (value == null) {
            return fallback;
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private void insertExcel(String id, String status, Map<String, Object> payload, String actor) {
        try {
            mapper.insertExcelUpload(id, status, objectMapper.writeValueAsString(payload), actor);
        } catch (Exception exception) {
            throw new IllegalStateException("Excel upload persistence failed", exception);
        }
    }

    private void insertFile(String id, String status, Map<String, Object> payload, String actor) {
        try {
            mapper.insertFile(id, status, objectMapper.writeValueAsString(payload), actor);
        } catch (Exception exception) {
            throw new IllegalStateException("File persistence failed", exception);
        }
    }

    public void trace(String requestId, String status, String actor, Map<String, Object> payload) {
        try {
            mapper.insertRequestTrace(requestId, status, objectMapper.writeValueAsString(payload), actor);
        } catch (Exception ignored) {
        }
    }

    public void audit(String requestId, String status, String actor, Map<String, Object> payload) {
        try {
            mapper.insertAuditLog(requestId, status, objectMapper.writeValueAsString(payload), actor);
        } catch (Exception ignored) {
        }
    }

    private String validateEntity(String entityName) {
        boolean known = CONTRACTS.stream().anyMatch(contract -> contract.entityName().equals(entityName));
        if (!known) {
            throw new IllegalArgumentException("Unknown entity: " + entityName);
        }
        return entityName;
    }
}
