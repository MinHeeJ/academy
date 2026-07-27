package kr.ac.knue.performance.common.api;

import kr.ac.knue.performance.common.application.*;
import kr.ac.knue.performance.common.domain.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class GenericApiController {
    private final FeatureService featureService;
    private final FeatureCatalog catalog = new FeatureCatalog();

    public GenericApiController(FeatureService featureService) {
        this.featureService = featureService;
    }

    @GetMapping("/api/health")
    public ApiResponse<Map<String,Object>> health(HttpServletRequest req) {
        return ApiResponse.ok(Map.of("status", "UP", "service", "common-foundation"), rid(req));
    }

    @GetMapping("/api/admin/users")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminUsers(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/users", q, from, to, page, size);
    }

    @PutMapping("/api/admin/users")
    public ResponseEntity<ApiResponse<Object>> putAdminUsers(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/users", requestBody);
    }

    @GetMapping("/api/admin/organizations")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminOrganizations(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/organizations", q, from, to, page, size);
    }

    @PutMapping("/api/admin/organizations")
    public ResponseEntity<ApiResponse<Object>> putAdminOrganizations(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/organizations", requestBody);
    }

    @GetMapping("/api/admin/appointments")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminAppointments(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/appointments", q, from, to, page, size);
    }

    @PutMapping("/api/admin/appointments")
    public ResponseEntity<ApiResponse<Object>> putAdminAppointments(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/appointments", requestBody);
    }

    @GetMapping("/api/admin/business-managers")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminBusinessManagers(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/business-managers", q, from, to, page, size);
    }

    @PutMapping("/api/admin/business-managers")
    public ResponseEntity<ApiResponse<Object>> putAdminBusinessManagers(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/business-managers", requestBody);
    }

    @GetMapping("/api/admin/roles")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminRoles(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/roles", q, from, to, page, size);
    }

    @PutMapping("/api/admin/roles")
    public ResponseEntity<ApiResponse<Object>> putAdminRoles(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/roles", requestBody);
    }

    @GetMapping("/api/admin/user-roles")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminUserRoles(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/user-roles", q, from, to, page, size);
    }

    @PutMapping("/api/admin/user-roles")
    public ResponseEntity<ApiResponse<Object>> putAdminUserRoles(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/user-roles", requestBody);
    }

    @GetMapping("/api/admin/menu-permissions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminMenuPermissions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/menu-permissions", q, from, to, page, size);
    }

    @PutMapping("/api/admin/menu-permissions")
    public ResponseEntity<ApiResponse<Object>> putAdminMenuPermissions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/menu-permissions", requestBody);
    }

    @GetMapping("/api/admin/function-permissions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminFunctionPermissions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/function-permissions", q, from, to, page, size);
    }

    @PutMapping("/api/admin/function-permissions")
    public ResponseEntity<ApiResponse<Object>> putAdminFunctionPermissions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/function-permissions", requestBody);
    }

    @GetMapping("/api/admin/data-scope-permissions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminDataScopePermissions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/data-scope-permissions", q, from, to, page, size);
    }

    @PutMapping("/api/admin/data-scope-permissions")
    public ResponseEntity<ApiResponse<Object>> putAdminDataScopePermissions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/data-scope-permissions", requestBody);
    }

    @GetMapping("/api/admin/period-permissions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminPeriodPermissions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/period-permissions", q, from, to, page, size);
    }

    @PutMapping("/api/admin/period-permissions")
    public ResponseEntity<ApiResponse<Object>> putAdminPeriodPermissions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/period-permissions", requestBody);
    }

    @GetMapping("/api/admin/temporary-permissions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminTemporaryPermissions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/temporary-permissions", q, from, to, page, size);
    }

    @PutMapping("/api/admin/temporary-permissions")
    public ResponseEntity<ApiResponse<Object>> putAdminTemporaryPermissions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/temporary-permissions", requestBody);
    }

    @GetMapping("/api/admin/permission-history")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminPermissionHistory(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/permission-history", q, from, to, page, size);
    }

    @GetMapping("/api/admin/menu-structures")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminMenuStructures(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/menu-structures", q, from, to, page, size);
    }

    @PutMapping("/api/admin/menu-structures")
    public ResponseEntity<ApiResponse<Object>> putAdminMenuStructures(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/menu-structures", requestBody);
    }

    @GetMapping("/api/admin/menus")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminMenus(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/menus", q, from, to, page, size);
    }

    @PutMapping("/api/admin/menus")
    public ResponseEntity<ApiResponse<Object>> putAdminMenus(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/menus", requestBody);
    }

    @GetMapping("/api/admin/menu-usage")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminMenuUsage(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/menu-usage", q, from, to, page, size);
    }

    @PutMapping("/api/admin/menu-usage")
    public ResponseEntity<ApiResponse<Object>> putAdminMenuUsage(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/menu-usage", requestBody);
    }

    @GetMapping("/api/admin/code-groups")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminCodeGroups(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/code-groups", q, from, to, page, size);
    }

    @PutMapping("/api/admin/code-groups")
    public ResponseEntity<ApiResponse<Object>> putAdminCodeGroups(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/code-groups", requestBody);
    }

    @GetMapping("/api/admin/codes")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminCodes(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/codes", q, from, to, page, size);
    }

    @PutMapping("/api/admin/codes")
    public ResponseEntity<ApiResponse<Object>> putAdminCodes(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/codes", requestBody);
    }

    @GetMapping("/api/admin/code-usage")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminCodeUsage(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/code-usage", q, from, to, page, size);
    }

    @PutMapping("/api/admin/code-usage")
    public ResponseEntity<ApiResponse<Object>> putAdminCodeUsage(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/code-usage", requestBody);
    }

    @GetMapping("/api/admin/settings")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminSettings(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/settings", q, from, to, page, size);
    }

    @PutMapping("/api/admin/settings")
    public ResponseEntity<ApiResponse<Object>> putAdminSettings(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/settings", requestBody);
    }

    @GetMapping("/api/admin/base-years")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminBaseYears(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/base-years", q, from, to, page, size);
    }

    @PutMapping("/api/admin/base-years")
    public ResponseEntity<ApiResponse<Object>> putAdminBaseYears(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/base-years", requestBody);
    }

    @GetMapping("/api/admin/file-policies")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminFilePolicies(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/file-policies", q, from, to, page, size);
    }

    @PutMapping("/api/admin/file-policies")
    public ResponseEntity<ApiResponse<Object>> putAdminFilePolicies(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/file-policies", requestBody);
    }

    @GetMapping("/api/admin/messages")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminMessages(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/messages", q, from, to, page, size);
    }

    @PutMapping("/api/admin/messages")
    public ResponseEntity<ApiResponse<Object>> putAdminMessages(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/messages", requestBody);
    }

    @GetMapping("/api/admin/notices")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminNotices(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/notices", q, from, to, page, size);
    }

    @PutMapping("/api/admin/notices")
    public ResponseEntity<ApiResponse<Object>> putAdminNotices(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/notices", requestBody);
    }

    @GetMapping("/api/admin/helps")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminHelps(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/helps", q, from, to, page, size);
    }

    @PutMapping("/api/admin/helps")
    public ResponseEntity<ApiResponse<Object>> putAdminHelps(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/helps", requestBody);
    }

    @GetMapping("/api/admin/manuals")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAdminManuals(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/admin/manuals", q, from, to, page, size);
    }

    @PutMapping("/api/admin/manuals")
    public ResponseEntity<ApiResponse<Object>> putAdminManuals(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/admin/manuals", requestBody);
    }

    @GetMapping("/api/attachments")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAttachments(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/attachments", q, from, to, page, size);
    }

    @PutMapping("/api/attachments")
    public ResponseEntity<ApiResponse<Object>> putAttachments(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/attachments", requestBody);
    }

    @GetMapping("/api/attachments/delete")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getAttachmentsDelete(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/attachments/delete", q, from, to, page, size);
    }

    @PutMapping("/api/attachments/delete")
    public ResponseEntity<ApiResponse<Object>> putAttachmentsDelete(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/attachments/delete", requestBody);
    }

    @GetMapping("/api/file-usages")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getFileUsages(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/file-usages", q, from, to, page, size);
    }

    @GetMapping("/api/excel-templates")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getExcelTemplates(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/excel-templates", q, from, to, page, size);
    }

    @PutMapping("/api/excel-templates")
    public ResponseEntity<ApiResponse<Object>> putExcelTemplates(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/excel-templates", requestBody);
    }

    @GetMapping("/api/excel-uploads")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getExcelUploads(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/excel-uploads", q, from, to, page, size);
    }

    @PostMapping("/api/excel-uploads")
    public ResponseEntity<ApiResponse<Object>> postExcelUploads(HttpServletRequest req, @Valid @RequestBody ExcelUploadRequest requestBody) {
        return upload(req, "/api/excel-uploads", requestBody);
    }

    @GetMapping("/api/excel-upload-history")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getExcelUploadHistory(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/excel-upload-history", q, from, to, page, size);
    }

    @GetMapping("/api/excel-upload-errors")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getExcelUploadErrors(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/excel-upload-errors", q, from, to, page, size);
    }

    @GetMapping("/api/excel-downloads")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getExcelDownloads(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/excel-downloads", q, from, to, page, size);
    }

    @GetMapping("/api/privacy-fields")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getPrivacyFields(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/privacy-fields", q, from, to, page, size);
    }

    @PutMapping("/api/privacy-fields")
    public ResponseEntity<ApiResponse<Object>> putPrivacyFields(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/privacy-fields", requestBody);
    }

    @GetMapping("/api/privacy-permissions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getPrivacyPermissions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/privacy-permissions", q, from, to, page, size);
    }

    @PutMapping("/api/privacy-permissions")
    public ResponseEntity<ApiResponse<Object>> putPrivacyPermissions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/privacy-permissions", requestBody);
    }

    @GetMapping("/api/privacy-access-logs")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getPrivacyAccessLogs(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/privacy-access-logs", q, from, to, page, size);
    }

    @GetMapping("/api/sessions/active")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getSessionsActive(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/sessions/active", q, from, to, page, size);
    }

    @PutMapping("/api/sessions/active")
    public ResponseEntity<ApiResponse<Object>> putSessionsActive(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/sessions/active", requestBody);
    }

    @GetMapping("/api/session-termination-logs")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getSessionTerminationLogs(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/session-termination-logs", q, from, to, page, size);
    }

    @GetMapping("/api/business-audit-logs")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getBusinessAuditLogs(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/business-audit-logs", q, from, to, page, size);
    }

    @GetMapping("/api/sensitive-access-logs")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getSensitiveAccessLogs(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/sensitive-access-logs", q, from, to, page, size);
    }

    @GetMapping("/api/permission-audit-logs")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getPermissionAuditLogs(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/permission-audit-logs", q, from, to, page, size);
    }

    @GetMapping("/api/batch-definitions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getBatchDefinitions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/batch-definitions", q, from, to, page, size);
    }

    @PutMapping("/api/batch-definitions")
    public ResponseEntity<ApiResponse<Object>> putBatchDefinitions(HttpServletRequest req, @Valid @RequestBody FeatureMutationRequest requestBody) {
        return save(req, "/api/batch-definitions", requestBody);
    }

    @GetMapping("/api/batch-executions")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getBatchExecutions(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/batch-executions", q, from, to, page, size);
    }

    @PostMapping("/api/batch-executions")
    public ResponseEntity<ApiResponse<Object>> postBatchExecutions(HttpServletRequest req, @Valid @RequestBody BatchExecutionRequest requestBody) {
        return batch(req, "/api/batch-executions", requestBody);
    }

    @GetMapping("/api/batch-results")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getBatchResults(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/batch-results", q, from, to, page, size);
    }

    @GetMapping("/api/batch-retries")
    public ResponseEntity<ApiResponse<Map<String,Object>>> getBatchRetries(HttpServletRequest req, @RequestParam(required=false) String q, @RequestParam(required=false) String from, @RequestParam(required=false) String to, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return list(req, "/api/batch-retries", q, from, to, page, size);
    }

    @PostMapping("/api/batch-retries")
    public ResponseEntity<ApiResponse<Object>> postBatchRetries(HttpServletRequest req, @Valid @RequestBody BatchExecutionRequest requestBody) {
        return batch(req, "/api/batch-retries", requestBody);
    }

    @DeleteMapping("/api/attachments/{businessId}")
    public ResponseEntity<ApiResponse<Object>> deleteAttachment(HttpServletRequest req, @PathVariable String businessId, @RequestParam String reason) {
        FeatureCatalog.FeatureDefinition feature = catalog.resolve("/api/attachments");
        ResponseEntity<ApiResponse<Object>> denied = deny(feature, req);
        if (denied != null) return denied;
        return ResponseEntity.ok(ApiResponse.ok(featureService.logicalDelete(feature, businessId, reason, actor(req), rid(req)), rid(req)));
    }

    private ResponseEntity<ApiResponse<Map<String,Object>>> list(HttpServletRequest req, String path, String q, String from, String to, int page, int size) {
        FeatureCatalog.FeatureDefinition feature = catalog.resolve(path);
        ResponseEntity<ApiResponse<Map<String,Object>>> denied = deny(feature, req);
        if (denied != null) return denied;
        Map<String,Object> data = new LinkedHashMap<>(featureService.list(feature, q, from, to, page, size));
        data.put("feature", feature.title());
        data.put("allowedRoles", feature.allowedRoles());
        return ResponseEntity.ok(ApiResponse.ok(data, rid(req)));
    }

    private ResponseEntity<ApiResponse<Object>> save(HttpServletRequest req, String path, FeatureMutationRequest requestBody) {
        FeatureCatalog.FeatureDefinition feature = catalog.resolve(path);
        ResponseEntity<ApiResponse<Object>> denied = deny(feature, req);
        if (denied != null) return denied;
        return ResponseEntity.ok(ApiResponse.ok(featureService.save(feature, requestBody, actor(req), rid(req)), rid(req)));
    }

    private ResponseEntity<ApiResponse<Object>> upload(HttpServletRequest req, String path, ExcelUploadRequest requestBody) {
        FeatureCatalog.FeatureDefinition feature = catalog.resolve(path);
        ResponseEntity<ApiResponse<Object>> denied = deny(feature, req);
        if (denied != null) return denied;
        return ResponseEntity.ok(ApiResponse.ok(featureService.uploadExcel(requestBody, actor(req), rid(req)), rid(req)));
    }

    private ResponseEntity<ApiResponse<Object>> batch(HttpServletRequest req, String path, BatchExecutionRequest requestBody) {
        FeatureCatalog.FeatureDefinition feature = catalog.resolve(path);
        ResponseEntity<ApiResponse<Object>> denied = deny(feature, req);
        if (denied != null) return denied;
        return ResponseEntity.ok(ApiResponse.ok(featureService.executeBatch(feature, requestBody, actor(req), rid(req)), rid(req)));
    }

    private <T> ResponseEntity<ApiResponse<T>> deny(FeatureCatalog.FeatureDefinition feature, HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        String effectiveRole = role == null || role.isBlank() ? "R09" : role;
        return feature.allowedRoles().contains(effectiveRole) ? null : ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("FORBIDDEN", "권한이 없습니다.", rid(req)));
    }

    private String actor(HttpServletRequest req) {
        String actorId = req.getHeader("X-User-Id");
        return actorId == null || actorId.isBlank() ? "seed-admin" : actorId;
    }

    private String rid(HttpServletRequest req) {
        String requestId = req.getHeader("X-Request-Id");
        return requestId == null || requestId.isBlank() ? "generated" : requestId;
    }
}
