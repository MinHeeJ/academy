package kr.ac.knue.evaluation.common.api;

import java.util.Map;
import kr.ac.knue.evaluation.common.domain.CommonRecord;
import kr.ac.knue.evaluation.common.service.CommonCatalogService;
import kr.ac.knue.evaluation.common.support.RequestIds;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CommonApiController {
    private final CommonCatalogService service;

    public CommonApiController(CommonCatalogService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/users")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listUsers(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/users")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/users", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-001", "CMN-FR-001", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-001", "CMN-FR-001", service.list("user_account", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/organizations")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listOrganizations(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/organizations")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/organizations", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-002", "CMN-FR-002", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-002", "CMN-FR-002", service.list("organization", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/positions")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listPositions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/positions")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/positions", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-003", "CMN-FR-003", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-003", "CMN-FR-003", service.list("position_assignment", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/business-assignments")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listBusinessAssignments(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/business-assignments")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/business-assignments", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-004", "CMN-FR-004", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-004", "CMN-FR-004", service.list("business_assignment", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/roles")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listRoles(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/roles")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/roles", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-005", "CMN-FR-005", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-005", "CMN-FR-005", service.list("role", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/user-roles")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listUserRoles(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/user-roles")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/user-roles", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-006", "CMN-FR-006", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-006", "CMN-FR-006", service.list("user_role_assignment", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/menu-permissions")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listMenuPermissions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/menu-permissions")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/menu-permissions", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-007", "CMN-FR-007", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-007", "CMN-FR-007", service.list("menu_permission", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/function-permissions")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listFunctionPermissions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/function-permissions")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/function-permissions", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-008", "CMN-FR-008", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-008", "CMN-FR-008", service.list("function_permission", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/data-scope-permissions")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listDataScopePermissions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/data-scope-permissions")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/data-scope-permissions", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-009", "CMN-FR-009", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-009", "CMN-FR-009", service.list("data_scope_permission", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/period-permissions")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listPeriodPermissions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/period-permissions")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/period-permissions", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-010", "CMN-FR-010", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-010", "CMN-FR-010", service.list("period_permission", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/temporary-permissions")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listTemporaryPermissions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/temporary-permissions")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/temporary-permissions", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-011", "CMN-FR-011", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-011", "CMN-FR-011", service.list("temporary_permission", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/authorization-change-logs")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listAuthorizationChangeLogs(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/authorization-change-logs")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/authorization-change-logs", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-012", "CMN-FR-012", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-012", "CMN-FR-012", service.list("authorization_change_log", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/menu-tree")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listMenuTree(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/menu-tree")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/menu-tree", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-013", "CMN-FR-013", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-013", "CMN-FR-013", service.list("menu", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/menus")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listMenus(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/menus")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/menus", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-014", "CMN-FR-014", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-014", "CMN-FR-014", service.list("menu", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/menu-usage")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listMenuUsage(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/menu-usage")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/menu-usage", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-015", "CMN-FR-015", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-015", "CMN-FR-015", service.list("menu_usage", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/code-groups")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listCodeGroups(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/code-groups")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/code-groups", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-016", "CMN-FR-016", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-016", "CMN-FR-016", service.list("code_group", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/codes")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listCodes(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/codes")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/codes", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-017", "CMN-FR-017", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-017", "CMN-FR-017", service.list("code_detail", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/code-usage")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listCodeUsage(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/code-usage")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/code-usage", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-018", "CMN-FR-018", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-018", "CMN-FR-018", service.list("code_detail", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/system-settings")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listSystemSettings(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/system-settings")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/system-settings", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-019", "CMN-FR-019", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-019", "CMN-FR-019", service.list("system_setting", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/base-years")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listBaseYears(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/base-years")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/base-years", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-020", "CMN-FR-020", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-020", "CMN-FR-020", service.list("base_year", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/file-policies")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listFilePolicies(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/file-policies")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/file-policies", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-021", "CMN-FR-021", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-021", "CMN-FR-021", service.list("file_policy", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/messages")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listMessages(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/messages")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/messages", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-022", "CMN-FR-022", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-022", "CMN-FR-022", service.list("message_template", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/notices")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listNotices(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/notices")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/notices", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-023", "CMN-FR-023", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-023", "CMN-FR-023", service.list("notice", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/help-topics")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listHelpTopics(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/help-topics")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/help-topics", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-024", "CMN-FR-024", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-024", "CMN-FR-024", service.list("help_topic", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/manuals")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listManuals(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/manuals")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/manuals", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-025", "CMN-FR-025", "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-025", "CMN-FR-025", service.list("manual_version", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/audit-logs")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listAuditLogs(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/audit-logs")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/audit-logs", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-027", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-027", null, service.list("audit_log", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/request-traces")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> getRequestTrace(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/request-traces")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/request-traces", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-032", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-032", null, service.list("request_trace", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/quality-gates")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> getQualityGateStatus(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/quality-gates")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/quality-gates", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-033", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-033", null, service.list("quality_gate_result", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/admin/batch-jobs")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listBatchJobs(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/batch-jobs")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/admin/batch-jobs", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-034", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-034", null, service.list("batch_job", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/korus-snapshots/users")
    public ResponseEntity<ApiResponse<GenericList<CommonRecord>>> listKorusUsers(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String filter) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/korus-snapshots/users")) {
            service.audit(resolvedRequestId, "FAILED", roleOrSystem(role), Map.of("apiPath", "/api/korus-snapshots/users", "requiredRole", "R09"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-035", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-035", null, service.list("korus_user_snapshot", filter, page, size), resolvedRequestId));
    }

    @GetMapping("/api/me/permissions")
    public ApiResponse<Map<String, Object>> getMyPermissions(@RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        return ApiResponse.ok("REQ-026", null, service.permissions(role), resolvedRequestId);
    }

    @GetMapping("/api/ui/state-catalog")
    public ApiResponse<Map<String, Object>> getUiStateCatalog(@RequestHeader(value = "X-Request-Id", required = false) String requestId) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        return ApiResponse.ok("REQ-029", null, Map.of("states", service.list("ui_state_rule", null, 0, 20).items()), resolvedRequestId);
    }

    @PatchMapping("/api/admin/code-usage/{codeId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCodeUsage(@PathVariable String codeId, @RequestBody Map<String, Object> request, @RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/code-usage/" + codeId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-028", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-028", null, service.updateCodeUsage(codeId, request, roleOrSystem(role), resolvedRequestId), resolvedRequestId));
    }

    @PostMapping("/api/admin/excel/uploads")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createExcelUpload(@RequestBody(required = false) Map<String, Object> request, @RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        if (!service.allowed(role, "/api/admin/excel/uploads")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail("REQ-030", null, "FORBIDDEN", "권한이 없습니다.", resolvedRequestId));
        }
        return ResponseEntity.ok(ApiResponse.ok("REQ-030", null, service.createExcelUpload(request == null ? Map.of() : request, roleOrSystem(role), resolvedRequestId), resolvedRequestId));
    }

    @PostMapping("/api/files")
    public ApiResponse<Map<String, Object>> createFile(@RequestBody(required = false) Map<String, Object> request, @RequestHeader(value = "X-Request-Id", required = false) String requestId, @RequestHeader(value = "X-Role", required = false) String role) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        return ApiResponse.ok("REQ-031", null, service.createFile(request == null ? Map.of() : request, roleOrSystem(role), resolvedRequestId), resolvedRequestId);
    }

    @GetMapping("/api/health")
    public ApiResponse<Map<String, Object>> getHealth(@RequestHeader(value = "X-Request-Id", required = false) String requestId) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        return ApiResponse.ok("REQ-036", null, service.health(), resolvedRequestId);
    }

    @GetMapping("/api/ui/reference-contract")
    public ApiResponse<Map<String, Object>> getUiReferenceContract(@RequestHeader(value = "X-Request-Id", required = false) String requestId) {
        String resolvedRequestId = RequestIds.resolve(requestId);
        return ApiResponse.ok("REQ-037", null, service.uiReference(), resolvedRequestId);
    }

    private String roleOrSystem(String role) {
        return role == null || role.isBlank() ? "system" : role;
    }
}
