package kr.ac.knue.cms.catalog;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import kr.ac.knue.cms.common.ApiResponse;
import kr.ac.knue.cms.common.RequestIdFilter;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController {
    private final CatalogService service;
    private final PermissionService permissionService;

    public CatalogController(CatalogService service, PermissionService permissionService) {
        this.service = service;
        this.permissionService = permissionService;
    }

    @GetMapping("/api/admin/users")
    public ApiResponse<Map<String, Object>> listUsers(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/users", "listUsers", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/organizations")
    public ApiResponse<Map<String, Object>> listOrganizations(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/organizations", "listOrganizations", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/positions")
    public ApiResponse<Map<String, Object>> listPositions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/positions", "listPositions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/business-assignments")
    public ApiResponse<Map<String, Object>> listBusinessAssignments(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/business-assignments", "listBusinessAssignments", keyword, filter, page, size);
    }

    @GetMapping("/api/korus-snapshots/users")
    public ApiResponse<Map<String, Object>> listKorusUsers(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/korus-snapshots/users", "listKorusUsers", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/roles")
    public ApiResponse<Map<String, Object>> listRoles(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/roles", "listRoles", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/user-roles")
    public ApiResponse<Map<String, Object>> listUserRoles(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/user-roles", "listUserRoles", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/menu-permissions")
    public ApiResponse<Map<String, Object>> listMenuPermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/menu-permissions", "listMenuPermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/function-permissions")
    public ApiResponse<Map<String, Object>> listFunctionPermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/function-permissions", "listFunctionPermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/data-scope-permissions")
    public ApiResponse<Map<String, Object>> listDataScopePermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/data-scope-permissions", "listDataScopePermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/period-permissions")
    public ApiResponse<Map<String, Object>> listPeriodPermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/period-permissions", "listPeriodPermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/temporary-permissions")
    public ApiResponse<Map<String, Object>> listTemporaryPermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/temporary-permissions", "listTemporaryPermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/authorization-change-logs")
    public ApiResponse<Map<String, Object>> listAuthorizationChangeLogs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/authorization-change-logs", "listAuthorizationChangeLogs", keyword, filter, page, size);
    }

    @GetMapping("/api/me/permissions")
    public ApiResponse<Map<String, Object>> getMyPermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/me/permissions", "getMyPermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/menu-tree")
    public ApiResponse<Map<String, Object>> listMenuTree(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/menu-tree", "listMenuTree", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/menus")
    public ApiResponse<Map<String, Object>> listMenus(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/menus", "listMenus", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/menu-usage")
    public ApiResponse<Map<String, Object>> listMenuUsage(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/menu-usage", "listMenuUsage", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/code-groups")
    public ApiResponse<Map<String, Object>> listCodeGroups(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/code-groups", "listCodeGroups", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/codes")
    public ApiResponse<Map<String, Object>> listCodes(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/codes", "listCodes", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/code-usage")
    public ApiResponse<Map<String, Object>> listCodeUsage(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/code-usage", "listCodeUsage", keyword, filter, page, size);
    }

    @PatchMapping("/api/admin/code-usage/{codeId}")
    public ApiResponse<Map<String, Object>> updateCodeUsage(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @PathVariable String codeId, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/admin/code-usage/{codeId}", role);
        return ApiResponse.ok(requestId(request), service.updateCodeUsage(codeId, body));
    }

    @GetMapping("/api/admin/system-settings")
    public ApiResponse<Map<String, Object>> listSystemSettings(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/system-settings", "listSystemSettings", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/base-years")
    public ApiResponse<Map<String, Object>> listBaseYears(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/base-years", "listBaseYears", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/file-policies")
    public ApiResponse<Map<String, Object>> listFilePolicies(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/file-policies", "listFilePolicies", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/messages")
    public ApiResponse<Map<String, Object>> listMessages(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/messages", "listMessages", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/notices")
    public ApiResponse<Map<String, Object>> listNotices(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/notices", "listNotices", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/help-topics")
    public ApiResponse<Map<String, Object>> listHelpTopics(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/help-topics", "listHelpTopics", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/manuals")
    public ApiResponse<Map<String, Object>> listManuals(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/manuals", "listManuals", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/audit-logs")
    public ApiResponse<Map<String, Object>> listAuditLogs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/audit-logs", "listAuditLogs", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/request-traces")
    public ApiResponse<Map<String, Object>> getRequestTrace(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/request-traces", "getRequestTrace", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/quality-gates")
    public ApiResponse<Map<String, Object>> getQualityGateStatus(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/quality-gates", "getQualityGateStatus", keyword, filter, page, size);
    }

    @GetMapping("/api/admin/batch-jobs")
    public ApiResponse<Map<String, Object>> listBatchJobs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/admin/batch-jobs", "listBatchJobs", keyword, filter, page, size);
    }

    @GetMapping("/api/ui/state-catalog")
    public ApiResponse<Map<String, Object>> getUiStateCatalog(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/ui/state-catalog", "getUiStateCatalog", keyword, filter, page, size);
    }

    @GetMapping("/api/health")
    public ApiResponse<Map<String, Object>> getHealth(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return ApiResponse.ok(requestId(request), service.health());
    }

    @GetMapping("/api/ui/reference-contract")
    public ApiResponse<Map<String, Object>> getUiReferenceContract(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/ui/reference-contract", "getUiReferenceContract", keyword, filter, page, size);
    }

    @GetMapping("/api/files/attachments")
    public ApiResponse<Map<String, Object>> listAttachments(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/files/attachments", "listAttachments", keyword, filter, page, size);
    }

    @DeleteMapping("/api/files/attachments/{fileId}")
    public ApiResponse<Map<String, Object>> deleteAttachment(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @PathVariable String fileId, @RequestBody(required = false) Map<String, Object> body) {
        permissionService.verify("/api/files/attachments/{fileId}", role);
        return ApiResponse.ok(requestId(request), service.deleteAttachment(fileId, body == null ? Map.of() : body));
    }

    @GetMapping("/api/files/usage-checks")
    public ApiResponse<Map<String, Object>> listFileUsageChecks(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/files/usage-checks", "listFileUsageChecks", keyword, filter, page, size);
    }

    @GetMapping("/api/excel/templates")
    public ApiResponse<Map<String, Object>> listExcelTemplates(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/excel/templates", "listExcelTemplates", keyword, filter, page, size);
    }

    @PostMapping("/api/excel/uploads")
    public ApiResponse<Map<String, Object>> createExcelUpload(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/excel/uploads", role);
        return ApiResponse.ok(requestId(request), service.create("createExcelUpload", body));
    }

    @GetMapping("/api/excel/uploads")
    public ApiResponse<Map<String, Object>> listExcelUploads(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/excel/uploads", "listExcelUploads", keyword, filter, page, size);
    }

    @GetMapping("/api/excel/uploads/{uploadId}/errors")
    public ApiResponse<Map<String, Object>> listExcelUploadErrors(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @PathVariable String uploadId, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/excel/uploads/{uploadId}/errors", "listExcelUploadErrors", keyword, filter, page, size);
    }

    @PostMapping("/api/excel/downloads")
    public ApiResponse<Map<String, Object>> createExcelDownload(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/excel/downloads", role);
        return ApiResponse.ok(requestId(request), service.create("createExcelDownload", body));
    }

    @PostMapping("/api/admin/excel/uploads")
    public ApiResponse<Map<String, Object>> createAdminExcelUpload(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/admin/excel/uploads", role);
        return ApiResponse.ok(requestId(request), service.create("createExcelUpload", body));
    }

    @PostMapping("/api/files")
    public ApiResponse<Map<String, Object>> createFile(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/files", role);
        return ApiResponse.ok(requestId(request), service.create("createFile", body));
    }

    @GetMapping("/api/privacy/field-policies")
    public ApiResponse<Map<String, Object>> listPrivacyFieldPolicies(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/privacy/field-policies", "listPrivacyFieldPolicies", keyword, filter, page, size);
    }

    @GetMapping("/api/privacy/permissions")
    public ApiResponse<Map<String, Object>> listPrivacyPermissions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/privacy/permissions", "listPrivacyPermissions", keyword, filter, page, size);
    }

    @GetMapping("/api/privacy/access-logs")
    public ApiResponse<Map<String, Object>> listPrivacyAccessLogs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/privacy/access-logs", "listPrivacyAccessLogs", keyword, filter, page, size);
    }

    @GetMapping("/api/security/sessions")
    public ApiResponse<Map<String, Object>> listActiveSessions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/security/sessions", "listActiveSessions", keyword, filter, page, size);
    }

    @GetMapping("/api/security/session-terminations")
    public ApiResponse<Map<String, Object>> listSessionTerminations(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/security/session-terminations", "listSessionTerminations", keyword, filter, page, size);
    }

    @GetMapping("/api/audit/business-logs")
    public ApiResponse<Map<String, Object>> listBusinessAuditLogs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/audit/business-logs", "listBusinessAuditLogs", keyword, filter, page, size);
    }

    @GetMapping("/api/audit/sensitive-access-logs")
    public ApiResponse<Map<String, Object>> listSensitiveAccessLogs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/audit/sensitive-access-logs", "listSensitiveAccessLogs", keyword, filter, page, size);
    }

    @GetMapping("/api/audit/authority-change-logs")
    public ApiResponse<Map<String, Object>> listAuthorityChangeLogs(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/audit/authority-change-logs", "listAuthorityChangeLogs", keyword, filter, page, size);
    }

    @GetMapping("/api/batches/definitions")
    public ApiResponse<Map<String, Object>> listBatchDefinitions(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/batches/definitions", "listBatchDefinitions", keyword, filter, page, size);
    }

    @PostMapping("/api/batches/executions")
    public ApiResponse<Map<String, Object>> createBatchExecution(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/batches/executions", role);
        return ApiResponse.ok(requestId(request), service.create("createBatchExecution", body));
    }

    @GetMapping("/api/batches/executions/{executionId}")
    public ApiResponse<Map<String, Object>> getBatchExecutionResult(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @PathVariable String executionId, @RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filter", required = false) String filter, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "20") int size) {
        return handleList(request, role, "/api/batches/executions/{executionId}", "getBatchExecutionResult", keyword, filter, page, size);
    }

    @PostMapping("/api/batches/retries")
    public ApiResponse<Map<String, Object>> createBatchRetry(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/batches/retries", role);
        return ApiResponse.ok(requestId(request), service.create("createBatchRetry", body));
    }

    @PostMapping("/api/security/sessions/{sessionId}/terminate")
    public ApiResponse<Map<String, Object>> terminateSession(HttpServletRequest request, @RequestHeader(value = "X-User-Role", required = false) String role, @PathVariable String sessionId, @RequestBody Map<String, Object> body) {
        permissionService.verify("/api/security/sessions/{sessionId}/terminate", role);
        return ApiResponse.ok(requestId(request), service.create("terminateSession", body));
    }

    private ApiResponse<Map<String, Object>> handleList(HttpServletRequest request, String role, String routeTemplate, String operationId, String keyword, String filter, int page, int size) {
        permissionService.verify(routeTemplate, role);
        return ApiResponse.ok(requestId(request), service.list(operationId, keyword, filter, page, size));
    }

    private String requestId(HttpServletRequest request) {
        Object value = request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE);
        return value == null ? "unknown" : value.toString();
    }
}
