package kr.ac.knue.common.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ResourceCatalog {
    private ResourceCatalog() {
    }

    public record ResourceSpec(String name, String tableName, String idColumn, List<String> columns, List<String> searchColumns) {
    }

    public static final Map<String, ResourceSpec> RESOURCES = Map.ofEntries(
        Map.entry("users", new ResourceSpec("users", "user_account", "user_id", List.of("user_id", "faculty_id", "enabled", "role_codes", "updated_at"), List.of("user_id", "faculty_id", "role_codes"))),
        Map.entry("organizations", new ResourceSpec("organizations", "organization", "org_code", List.of("org_code", "parent_org_code", "org_name", "org_type", "effective_from", "effective_to", "active"), List.of("org_code", "org_name", "org_type"))),
        Map.entry("appointments", new ResourceSpec("appointments", "appointment", "appointment_id", List.of("appointment_id", "user_id", "org_code", "appointment_code", "effective_from", "effective_to", "status"), List.of("user_id", "org_code", "appointment_code"))),
        Map.entry("roles", new ResourceSpec("roles", "role", "role_code", List.of("role_code", "role_name", "purpose", "grant_criteria", "data_scope", "active"), List.of("role_code", "role_name", "data_scope"))),
        Map.entry("user-roles", new ResourceSpec("user-roles", "user_role_assignment", "assignment_id", List.of("assignment_id", "user_id", "role_code", "approved_by", "valid_from", "valid_to", "status"), List.of("user_id", "role_code", "approved_by"))),
        Map.entry("permissions", new ResourceSpec("permissions", "permission_policy", "policy_id", List.of("policy_id", "role_code", "menu_id", "can_read", "can_create", "can_update", "can_delete", "can_excel", "active"), List.of("role_code", "menu_id"))),
        Map.entry("menus", new ResourceSpec("menus", "menu", "menu_id", List.of("menu_id", "parent_menu_id", "menu_name", "screen_id", "url", "icon", "business_area", "display_order", "active"), List.of("menu_id", "menu_name", "url"))),
        Map.entry("code-groups", new ResourceSpec("code-groups", "code_group", "group_id", List.of("group_id", "group_name", "description", "owner_department", "active"), List.of("group_id", "group_name", "owner_department"))),
        Map.entry("code-details", new ResourceSpec("code-details", "code_detail", "code_id", List.of("code_id", "group_id", "code_value", "code_name", "parent_code_value", "sort_order", "extra_attributes", "active", "effective_from", "effective_to"), List.of("code_value", "code_name"))),
        Map.entry("settings", new ResourceSpec("settings", "system_setting", "setting_key", List.of("setting_key", "setting_value", "setting_type", "description", "active"), List.of("setting_key", "setting_value"))),
        Map.entry("base-years", new ResourceSpec("base-years", "base_year", "year", List.of("year", "default_search_year", "current_year", "copy_status", "active"), List.of("copy_status"))),
        Map.entry("file-policies", new ResourceSpec("file-policies", "file_policy", "business_code", List.of("business_code", "max_size_mb", "max_file_count", "allowed_extensions", "malware_scan_required", "active"), List.of("business_code", "allowed_extensions"))),
        Map.entry("attachments", new ResourceSpec("attachments", "attachment_file", "file_id", List.of("file_id", "business_code", "business_key", "original_name", "content_type", "file_size", "scan_status", "status", "created_at"), List.of("business_key", "original_name", "scan_status"))),
        Map.entry("templates", new ResourceSpec("templates", "excel_template", "template_id", List.of("template_id", "template_code", "template_name", "version_no", "required_columns", "effective_from", "active"), List.of("template_code", "template_name"))),
        Map.entry("uploads", new ResourceSpec("uploads", "excel_upload_job", "upload_id", List.of("upload_id", "template_code", "original_name", "status", "total_rows", "error_rows", "error_summary", "created_at"), List.of("template_code", "original_name", "status"))),
        Map.entry("downloads", new ResourceSpec("downloads", "excel_download_job", "download_id", List.of("download_id", "download_type", "status", "file_name", "criteria_json", "created_at"), List.of("download_type", "status", "file_name"))),
        Map.entry("privacy-policies", new ResourceSpec("privacy-policies", "privacy_policy", "field_key", List.of("field_key", "privacy_grade", "masking_rule", "encryption_required", "audit_required", "active"), List.of("field_key", "privacy_grade"))),
        Map.entry("privacy-audits", new ResourceSpec("privacy-audits", "audit_log", "audit_id", List.of("audit_id", "actor_id", "action_type", "target_type", "target_id", "created_at", "request_id"), List.of("actor_id", "action_type", "target_type"))),
        Map.entry("sessions", new ResourceSpec("sessions", "access_session", "session_id", List.of("session_id", "user_id", "status", "login_at", "terminated_at", "termination_reason"), List.of("session_id", "user_id", "status"))),
        Map.entry("session-history", new ResourceSpec("session-history", "access_session", "session_id", List.of("session_id", "user_id", "status", "login_at", "terminated_at", "termination_reason"), List.of("session_id", "user_id", "termination_reason"))),
        Map.entry("audit-logs", new ResourceSpec("audit-logs", "audit_log", "audit_id", List.of("audit_id", "actor_id", "action_type", "target_type", "target_id", "reason", "created_at", "request_id"), List.of("actor_id", "action_type", "target_type", "target_id"))),
        Map.entry("batch-definitions", new ResourceSpec("batch-definitions", "batch_definition", "batch_id", List.of("batch_id", "batch_name", "cron_expression", "enabled", "description"), List.of("batch_id", "batch_name"))),
        Map.entry("batch-runs", new ResourceSpec("batch-runs", "batch_run", "run_id", List.of("run_id", "batch_id", "status", "started_at", "ended_at", "result_summary", "original_run_id"), List.of("batch_id", "status", "result_summary")))
    );

    public static ResourceSpec require(String name) {
        ResourceSpec spec = RESOURCES.get(name);
        if (spec == null) {
            throw new IllegalArgumentException("지원하지 않는 리소스입니다: " + name);
        }
        return spec;
    }

    public static Set<String> names() {
        return RESOURCES.keySet();
    }
}
