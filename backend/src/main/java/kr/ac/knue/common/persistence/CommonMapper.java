package kr.ac.knue.common.persistence;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CommonMapper {
    @SelectProvider(type = GenericSqlProvider.class, method = "selectPage")
    List<Map<String, Object>> selectPage(@Param("table") String table, @Param("columns") List<String> columns, @Param("searchColumns") List<String> searchColumns, @Param("keyword") String keyword, @Param("size") int size, @Param("offset") int offset);

    @SelectProvider(type = GenericSqlProvider.class, method = "countRows")
    long countRows(@Param("table") String table, @Param("searchColumns") List<String> searchColumns, @Param("keyword") String keyword);

    @Select("SELECT user_id, password_hash, enabled FROM user_account WHERE user_id = #{userId}")
    Map<String, Object> findLoginUser(@Param("userId") String userId);

    @Insert("INSERT INTO access_session(session_id, user_id, status, login_at) VALUES (#{sessionId}, #{userId}, 'ACTIVE', now())")
    void insertSession(@Param("sessionId") String sessionId, @Param("userId") String userId);

    @Update("UPDATE access_session SET status='TERMINATED', terminated_at=now(), termination_reason=#{reason} WHERE session_id=#{sessionId} AND status='ACTIVE'")
    int terminateSession(@Param("sessionId") String sessionId, @Param("reason") String reason);

    @Insert("INSERT INTO audit_log(actor_id, action_type, target_type, target_id, before_json, after_json, reason, request_id, created_at) VALUES (#{actorId}, #{actionType}, #{targetType}, #{targetId}, CAST(#{beforeJson} AS jsonb), CAST(#{afterJson} AS jsonb), #{reason}, #{requestId}, now())")
    void insertAudit(@Param("actorId") String actorId, @Param("actionType") String actionType, @Param("targetType") String targetType, @Param("targetId") String targetId, @Param("beforeJson") String beforeJson, @Param("afterJson") String afterJson, @Param("reason") String reason, @Param("requestId") String requestId);

    @Update("UPDATE user_account SET enabled = CAST(#{enabled} AS boolean), role_codes = COALESCE(#{roleCodes}, role_codes), updated_at=now() WHERE user_id = #{userId}")
    int updateUser(@Param("userId") String userId, @Param("enabled") String enabled, @Param("roleCodes") String roleCodes);

    @Insert("INSERT INTO organization(org_code, parent_org_code, org_name, org_type, effective_from, effective_to, active) VALUES (#{orgCode}, #{parentOrgCode}, #{orgName}, #{orgType}, CAST(#{effectiveFrom} AS date), CAST(#{effectiveTo} AS date), true) ON CONFLICT (org_code) DO UPDATE SET parent_org_code=EXCLUDED.parent_org_code, org_name=EXCLUDED.org_name, org_type=EXCLUDED.org_type, effective_from=EXCLUDED.effective_from, effective_to=EXCLUDED.effective_to")
    void upsertOrganization(@Param("orgCode") String orgCode, @Param("parentOrgCode") String parentOrgCode, @Param("orgName") String orgName, @Param("orgType") String orgType, @Param("effectiveFrom") String effectiveFrom, @Param("effectiveTo") String effectiveTo);

    @Insert("INSERT INTO appointment(user_id, org_code, appointment_code, effective_from, effective_to, status) VALUES (#{userId}, #{orgCode}, #{appointmentCode}, CAST(#{effectiveFrom} AS date), CAST(#{effectiveTo} AS date), 'ACTIVE')")
    void insertAppointment(@Param("userId") String userId, @Param("orgCode") String orgCode, @Param("appointmentCode") String appointmentCode, @Param("effectiveFrom") String effectiveFrom, @Param("effectiveTo") String effectiveTo);

    @Update("UPDATE role SET role_name=COALESCE(#{roleName}, role_name), purpose=COALESCE(#{purpose}, purpose), grant_criteria=COALESCE(#{grantCriteria}, grant_criteria), data_scope=COALESCE(#{dataScope}, data_scope), active=true WHERE role_code=#{roleCode}")
    int updateRole(@Param("roleCode") String roleCode, @Param("roleName") String roleName, @Param("purpose") String purpose, @Param("grantCriteria") String grantCriteria, @Param("dataScope") String dataScope);

    @Insert("INSERT INTO user_role_assignment(user_id, role_code, approved_by, valid_from, valid_to, status) VALUES (#{userId}, #{roleCode}, #{approvedBy}, CAST(#{validFrom} AS date), CAST(#{validTo} AS date), 'ACTIVE')")
    void assignRole(@Param("userId") String userId, @Param("roleCode") String roleCode, @Param("approvedBy") String approvedBy, @Param("validFrom") String validFrom, @Param("validTo") String validTo);

    @Update("UPDATE user_role_assignment SET status='REVOKED', ended_at=now(), revoke_reason=#{reason} WHERE assignment_id = CAST(#{assignmentId} AS bigint) AND status='ACTIVE'")
    int revokeRole(@Param("assignmentId") String assignmentId, @Param("reason") String reason);

    @Insert("INSERT INTO permission_policy(role_code, menu_id, can_read, can_create, can_update, can_delete, can_excel, active) VALUES (#{roleCode}, #{menuId}, CAST(#{canRead} AS boolean), CAST(#{canCreate} AS boolean), CAST(#{canUpdate} AS boolean), CAST(#{canDelete} AS boolean), CAST(#{canExcel} AS boolean), true) ON CONFLICT (role_code, menu_id) DO UPDATE SET can_read=EXCLUDED.can_read, can_create=EXCLUDED.can_create, can_update=EXCLUDED.can_update, can_delete=EXCLUDED.can_delete, can_excel=EXCLUDED.can_excel, active=true")
    void savePermission(@Param("roleCode") String roleCode, @Param("menuId") String menuId, @Param("canRead") String canRead, @Param("canCreate") String canCreate, @Param("canUpdate") String canUpdate, @Param("canDelete") String canDelete, @Param("canExcel") String canExcel);

    @Insert("INSERT INTO menu(menu_id, parent_menu_id, menu_name, screen_id, url, icon, business_area, display_order, active) VALUES (#{menuId}, #{parentMenuId}, #{menuName}, #{screenId}, #{url}, #{icon}, #{businessArea}, CAST(#{displayOrder} AS integer), CAST(#{active} AS boolean)) ON CONFLICT (menu_id) DO UPDATE SET parent_menu_id=EXCLUDED.parent_menu_id, menu_name=EXCLUDED.menu_name, screen_id=EXCLUDED.screen_id, url=EXCLUDED.url, icon=EXCLUDED.icon, business_area=EXCLUDED.business_area, display_order=EXCLUDED.display_order, active=EXCLUDED.active")
    void upsertMenu(@Param("menuId") String menuId, @Param("parentMenuId") String parentMenuId, @Param("menuName") String menuName, @Param("screenId") String screenId, @Param("url") String url, @Param("icon") String icon, @Param("businessArea") String businessArea, @Param("displayOrder") String displayOrder, @Param("active") String active);

    @Insert("INSERT INTO code_group(group_id, group_name, description, owner_department, active) VALUES (#{groupId}, #{groupName}, #{description}, #{ownerDepartment}, true) ON CONFLICT (group_id) DO UPDATE SET group_name=EXCLUDED.group_name, description=EXCLUDED.description, owner_department=EXCLUDED.owner_department")
    void upsertCodeGroup(@Param("groupId") String groupId, @Param("groupName") String groupName, @Param("description") String description, @Param("ownerDepartment") String ownerDepartment);

    @Insert("INSERT INTO code_detail(group_id, code_value, code_name, parent_code_value, sort_order, extra_attributes, active, effective_from, effective_to) VALUES (#{groupId}, #{codeValue}, #{codeName}, #{parentCodeValue}, CAST(#{sortOrder} AS integer), CAST(#{extraAttributes} AS jsonb), CAST(#{active} AS boolean), CAST(#{effectiveFrom} AS date), CAST(#{effectiveTo} AS date)) ON CONFLICT (group_id, code_value) DO UPDATE SET code_name=EXCLUDED.code_name, parent_code_value=EXCLUDED.parent_code_value, sort_order=EXCLUDED.sort_order, extra_attributes=EXCLUDED.extra_attributes, active=EXCLUDED.active, effective_from=EXCLUDED.effective_from, effective_to=EXCLUDED.effective_to")
    void upsertCodeDetail(@Param("groupId") String groupId, @Param("codeValue") String codeValue, @Param("codeName") String codeName, @Param("parentCodeValue") String parentCodeValue, @Param("sortOrder") String sortOrder, @Param("extraAttributes") String extraAttributes, @Param("active") String active, @Param("effectiveFrom") String effectiveFrom, @Param("effectiveTo") String effectiveTo);

    @Insert("INSERT INTO system_setting(setting_key, setting_value, setting_type, description, active) VALUES (#{settingKey}, #{settingValue}, #{settingType}, #{description}, true) ON CONFLICT (setting_key) DO UPDATE SET setting_value=EXCLUDED.setting_value, setting_type=EXCLUDED.setting_type, description=EXCLUDED.description")
    void upsertSetting(@Param("settingKey") String settingKey, @Param("settingValue") String settingValue, @Param("settingType") String settingType, @Param("description") String description);

    @Insert("INSERT INTO base_year(year, default_search_year, current_year, copy_status, active) VALUES (CAST(#{year} AS integer), CAST(#{defaultSearchYear} AS boolean), CAST(#{currentYear} AS boolean), #{copyStatus}, true) ON CONFLICT (year) DO UPDATE SET default_search_year=EXCLUDED.default_search_year, current_year=EXCLUDED.current_year, copy_status=EXCLUDED.copy_status")
    void upsertBaseYear(@Param("year") String year, @Param("defaultSearchYear") String defaultSearchYear, @Param("currentYear") String currentYear, @Param("copyStatus") String copyStatus);

    @Insert("INSERT INTO file_policy(business_code, max_size_mb, max_file_count, allowed_extensions, malware_scan_required, active) VALUES (#{businessCode}, CAST(#{maxSizeMb} AS integer), CAST(#{maxFileCount} AS integer), #{allowedExtensions}, CAST(#{malwareScanRequired} AS boolean), true) ON CONFLICT (business_code) DO UPDATE SET max_size_mb=EXCLUDED.max_size_mb, max_file_count=EXCLUDED.max_file_count, allowed_extensions=EXCLUDED.allowed_extensions, malware_scan_required=EXCLUDED.malware_scan_required")
    void upsertFilePolicy(@Param("businessCode") String businessCode, @Param("maxSizeMb") String maxSizeMb, @Param("maxFileCount") String maxFileCount, @Param("allowedExtensions") String allowedExtensions, @Param("malwareScanRequired") String malwareScanRequired);

    @Insert("INSERT INTO attachment_file(file_id, business_code, business_key, original_name, content_type, file_size, scan_status, status, storage_key, created_at) VALUES (gen_random_uuid(), #{businessCode}, #{businessKey}, #{originalName}, #{contentType}, CAST(#{fileSize} AS bigint), 'CLEAN', 'ACTIVE', #{storageKey}, now())")
    void insertAttachment(@Param("businessCode") String businessCode, @Param("businessKey") String businessKey, @Param("originalName") String originalName, @Param("contentType") String contentType, @Param("fileSize") String fileSize, @Param("storageKey") String storageKey);

    @Update("UPDATE attachment_file SET status='DELETED', deleted_at=now(), delete_reason=#{reason} WHERE file_id = CAST(#{fileId} AS uuid) AND status <> 'DELETED'")
    int deleteAttachment(@Param("fileId") String fileId, @Param("reason") String reason);

    @Insert("INSERT INTO excel_template(template_code, template_name, version_no, required_columns, effective_from, active) VALUES (#{templateCode}, #{templateName}, CAST(#{versionNo} AS integer), #{requiredColumns}, CAST(#{effectiveFrom} AS date), true)")
    void insertExcelTemplate(@Param("templateCode") String templateCode, @Param("templateName") String templateName, @Param("versionNo") String versionNo, @Param("requiredColumns") String requiredColumns, @Param("effectiveFrom") String effectiveFrom);

    @Insert("INSERT INTO excel_upload_job(upload_id, template_code, original_name, status, total_rows, error_rows, error_summary, created_at) VALUES (gen_random_uuid(), #{templateCode}, #{originalName}, #{status}, CAST(#{totalRows} AS integer), CAST(#{errorRows} AS integer), #{errorSummary}, now())")
    void insertExcelUpload(@Param("templateCode") String templateCode, @Param("originalName") String originalName, @Param("status") String status, @Param("totalRows") String totalRows, @Param("errorRows") String errorRows, @Param("errorSummary") String errorSummary);

    @Insert("INSERT INTO excel_download_job(download_id, download_type, status, file_name, criteria_json, created_at) VALUES (gen_random_uuid(), #{downloadType}, 'CREATED', #{fileName}, CAST(#{criteriaJson} AS jsonb), now())")
    void insertExcelDownload(@Param("downloadType") String downloadType, @Param("fileName") String fileName, @Param("criteriaJson") String criteriaJson);

    @Insert("INSERT INTO privacy_policy(field_key, privacy_grade, masking_rule, encryption_required, audit_required, active) VALUES (#{fieldKey}, #{privacyGrade}, #{maskingRule}, CAST(#{encryptionRequired} AS boolean), CAST(#{auditRequired} AS boolean), true) ON CONFLICT (field_key) DO UPDATE SET privacy_grade=EXCLUDED.privacy_grade, masking_rule=EXCLUDED.masking_rule, encryption_required=EXCLUDED.encryption_required, audit_required=EXCLUDED.audit_required")
    void upsertPrivacyPolicy(@Param("fieldKey") String fieldKey, @Param("privacyGrade") String privacyGrade, @Param("maskingRule") String maskingRule, @Param("encryptionRequired") String encryptionRequired, @Param("auditRequired") String auditRequired);

    @Insert("INSERT INTO batch_definition(batch_id, batch_name, cron_expression, enabled, description) VALUES (#{batchId}, #{batchName}, #{cronExpression}, CAST(#{enabled} AS boolean), #{description}) ON CONFLICT (batch_id) DO UPDATE SET batch_name=EXCLUDED.batch_name, cron_expression=EXCLUDED.cron_expression, enabled=EXCLUDED.enabled, description=EXCLUDED.description")
    void upsertBatchDefinition(@Param("batchId") String batchId, @Param("batchName") String batchName, @Param("cronExpression") String cronExpression, @Param("enabled") String enabled, @Param("description") String description);

    @Insert("INSERT INTO batch_run(run_id, batch_id, status, started_at, result_summary) VALUES (gen_random_uuid(), #{batchId}, 'RUNNING', now(), '수동 실행 접수')")
    void insertBatchRun(@Param("batchId") String batchId);

    @Update("UPDATE batch_run SET status=#{status}, ended_at=now(), result_summary=#{summary} WHERE run_id = CAST(#{runId} AS uuid)")
    int updateBatchRunStatus(@Param("runId") String runId, @Param("status") String status, @Param("summary") String summary);

    @Insert("INSERT INTO batch_run(run_id, batch_id, status, started_at, result_summary, original_run_id) SELECT gen_random_uuid(), batch_id, 'RUNNING', now(), '재실행 접수', run_id FROM batch_run WHERE run_id = CAST(#{runId} AS uuid)")
    void retryBatchRun(@Param("runId") String runId);
}
