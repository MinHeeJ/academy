package kr.ac.knue.performance.common.application;

import java.util.*;
import java.util.stream.Collectors;

public class FeatureCatalog {
    private final Map<String, FeatureDefinition> byPath = new LinkedHashMap<>();
    private final Set<String> allowedTables = new LinkedHashSet<>();

    public FeatureCatalog() {
        register("/api/admin/users", "admin-users", "사용자 관리", "R09", "app_user", "app_user_id", "CMN-FR-001");
        register("/api/admin/organizations", "admin-organizations", "조직 관리", "R09", "organization", "organization_id", "CMN-FR-002");
        register("/api/admin/appointments", "admin-appointments", "보직 관리", "R09", "appointment", "appointment_id", "CMN-FR-003");
        register("/api/admin/business-managers", "admin-business-managers", "업무담당자 관리", "R09", "business_manager_assignment", "business_manager_assignment_id", "CMN-FR-004");
        register("/api/admin/roles", "admin-roles", "역할 관리", "R09", "role", "role_id", "CMN-FR-005");
        register("/api/admin/user-roles", "admin-user-roles", "사용자 역할 관리", "R09", "user_role_assignment", "user_role_assignment_id", "CMN-FR-006");
        register("/api/admin/menu-permissions", "admin-menu-permissions", "메뉴 권한 관리", "R09", "permission_policy", "permission_policy_id", "CMN-FR-007");
        register("/api/admin/function-permissions", "admin-function-permissions", "기능 권한 관리", "R09", "permission_policy", "permission_policy_id", "CMN-FR-008");
        register("/api/admin/data-scope-permissions", "admin-data-scope-permissions", "데이터 범위 권한", "R09", "permission_policy", "permission_policy_id", "CMN-FR-009");
        register("/api/admin/period-permissions", "admin-period-permissions", "기간별 권한 관리", "R09", "permission_policy", "permission_policy_id", "CMN-FR-010");
        register("/api/admin/temporary-permissions", "admin-temporary-permissions", "임시 권한 관리", "R09", "permission_policy", "permission_policy_id", "CMN-FR-011");
        register("/api/admin/permission-history", "admin-permission-history", "권한 이력", "R09", "permission_change_history", "permission_change_history_id", "CMN-FR-012");
        register("/api/admin/menu-structures", "admin-menu-structures", "메뉴 구조 관리", "R09", "menu", "menu_id", "CMN-FR-013");
        register("/api/admin/menus", "admin-menus", "메뉴 정보 관리", "R09", "menu", "menu_id", "CMN-FR-014");
        register("/api/admin/menu-usage", "admin-menu-usage", "메뉴 사용 관리", "R09", "menu", "menu_id", "CMN-FR-015");
        register("/api/admin/code-groups", "admin-code-groups", "코드그룹 관리", "R09", "common_code_group", "common_code_group_id", "CMN-FR-016");
        register("/api/admin/codes", "admin-codes", "상세코드 관리", "R09", "common_code", "common_code_id", "CMN-FR-017");
        register("/api/admin/code-usage", "admin-code-usage", "코드 사용 관리", "R09", "common_code", "common_code_id", "CMN-FR-018");
        register("/api/admin/settings", "admin-settings", "공통 환경설정", "R09", "system_setting", "system_setting_id", "CMN-FR-019");
        register("/api/admin/base-years", "admin-base-years", "기준연도 관리", "R09", "system_setting", "system_setting_id", "CMN-FR-020");
        register("/api/admin/file-policies", "admin-file-policies", "파일정책 관리", "R09", "system_setting", "system_setting_id", "CMN-FR-021");
        register("/api/admin/messages", "admin-messages", "메시지 관리", "R09", "system_setting", "system_setting_id", "CMN-FR-022");
        register("/api/admin/notices", "admin-notices", "공지사항 관리", "R09", "notice", "notice_id", "CMN-FR-023");
        register("/api/admin/helps", "admin-helps", "도움말 관리", "R09", "help_content", "help_content_id", "CMN-FR-024");
        register("/api/admin/manuals", "admin-manuals", "매뉴얼 관리", "R09", "manual_version", "manual_version_id", "CMN-FR-025");
        register("/api/attachments", "attachments", "첨부파일", "R07,R09", "file_asset", "file_asset_id", "CMN-FR-052");
        register("/api/attachments/delete", "attachments-delete", "첨부파일 삭제", "R07,R09", "file_asset", "file_asset_id", "CMN-FR-053");
        register("/api/file-usages", "file-usages", "파일 사용현황", "R09", "file_asset", "file_asset_id", "CMN-FR-054");
        register("/api/excel-templates", "excel-templates", "업로드 양식 관리", "R07,R09", "excel_template", "excel_template_id", "CMN-FR-055");
        register("/api/excel-uploads", "excel-uploads", "엑셀 업로드", "R07,R09", "excel_upload_job", "excel_upload_job_id", "CMN-FR-056");
        register("/api/excel-upload-history", "excel-upload-history", "업로드 이력", "R07,R09", "excel_upload_job", "excel_upload_job_id", "CMN-FR-057");
        register("/api/excel-upload-errors", "excel-upload-errors", "업로드 오류 관리", "R07,R09", "excel_upload_error", "excel_upload_error_id", "CMN-FR-058");
        register("/api/excel-downloads", "excel-downloads", "엑셀 다운로드", "R07,R09", "excel_download_history", "excel_download_history_id", "CMN-FR-059");
        register("/api/privacy-fields", "privacy-fields", "개인정보 항목 관리", "R09", "privacy_field_policy", "privacy_field_policy_id", "CMN-FR-071");
        register("/api/privacy-permissions", "privacy-permissions", "개인정보권한", "R09", "privacy_field_policy", "privacy_field_policy_id", "CMN-FR-072");
        register("/api/privacy-access-logs", "privacy-access-logs", "개인정보 처리이력", "R09", "audit_log", "audit_id", "CMN-FR-073");
        register("/api/sessions/active", "sessions-active", "접속현황", "R09", "session_record", "session_record_id", "CMN-FR-074");
        register("/api/session-termination-logs", "session-termination-logs", "로그아웃·만료 이력", "R09", "session_record", "session_record_id", "CMN-FR-075");
        register("/api/business-audit-logs", "business-audit-logs", "업무처리 로그", "R08,R09", "audit_log", "audit_id", "CMN-FR-076");
        register("/api/sensitive-access-logs", "sensitive-access-logs", "중요정보 로그", "R09", "audit_log", "audit_id", "CMN-FR-077");
        register("/api/permission-audit-logs", "permission-audit-logs", "권한변경 로그", "R08,R09", "audit_log", "audit_id", "CMN-FR-078");
        register("/api/batch-definitions", "batch-definitions", "배치 정의 관리", "R09", "batch_definition", "batch_definition_id", "CMN-FR-079");
        register("/api/batch-executions", "batch-executions", "배치 실행 관리", "R09", "batch_execution", "batch_execution_id", "CMN-FR-080");
        register("/api/batch-results", "batch-results", "배치 결과", "R09", "batch_execution", "batch_execution_id", "CMN-FR-081");
        register("/api/batch-retries", "batch-retries", "배치 오류 재처리", "R09", "batch_execution", "batch_execution_id", "CMN-FR-082");
    }

    private void register(String path, String featureKey, String title, String roles, String tableName, String idColumn, String sourceId) {
        allowedTables.add(tableName);
        byPath.put(path, new FeatureDefinition(
            path,
            featureKey,
            title,
            Arrays.stream(roles.split(",")).collect(Collectors.toUnmodifiableSet()),
            tableName,
            idColumn,
            sourceId
        ));
    }

    public FeatureDefinition resolve(String apiPath) {
        return byPath.getOrDefault(
            apiPath,
            new FeatureDefinition(apiPath, apiPath.replace("/api/", "").replace('/', '-'), "공통 기능", Set.of("R09"), "common_feature_record", "record_id", "CMN-FR-COMMON")
        );
    }

    public boolean isSafeTable(FeatureDefinition definition) {
        return allowedTables.contains(definition.tableName()) || "common_feature_record".equals(definition.tableName());
    }

    public record FeatureDefinition(String path, String featureKey, String title, Set<String> allowedRoles, String tableName, String idColumn, String sourceId) {}
}
