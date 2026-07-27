package kr.ac.knue.common.api;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import kr.ac.knue.common.config.RequestIdFilter;
import kr.ac.knue.common.service.AuthService;
import kr.ac.knue.common.service.CommonService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CommonController {
    private final CommonService service;
    private final AuthService authService;

    public CommonController(CommonService service, AuthService authService) {
        this.service = service;
        this.authService = authService;
    }

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> getHealth(HttpServletRequest request) {
        return ApiResponse.ok(Map.of("status", "UP", "service", "academy-common"), requestId(request));
    }

    @PostMapping("/auth/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> body, HttpServletRequest request, HttpServletResponse response) {
        Map<String, Object> login = authService.login(body.getOrDefault("userId", ""), body.getOrDefault("password", ""));
        ResponseCookie cookie = ResponseCookie.from("ACADEMY_SESSION", String.valueOf(login.get("sessionId"))).httpOnly(true).sameSite("Lax").path("/").maxAge(3600).build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ApiResponse.ok(login, requestId(request));
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("ACADEMY_SESSION", "").httpOnly(true).sameSite("Lax").path("/").maxAge(0).build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ApiResponse.ok(Map.of("status", "TERMINATED"), requestId(request));
    }

    @GetMapping("/admin/users") public ApiResponse<PageResponse> searchUsers(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("users", keyword, page, size, r); }
    @PatchMapping("/admin/users/{userId}") public ApiResponse<Map<String,Object>> updateUserAccount(@PathVariable String userId, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateUserAccount", userId, c, r); }
    @GetMapping("/admin/organizations") public ApiResponse<PageResponse> searchOrganizations(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("organizations", keyword, page, size, r); }
    @PutMapping("/admin/organizations/{orgCode}") public ApiResponse<Map<String,Object>> upsertOrganization(@PathVariable String orgCode, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("upsertOrganization", orgCode, c, r); }
    @GetMapping("/admin/appointments") public ApiResponse<PageResponse> searchAppointments(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("appointments", keyword, page, size, r); }
    @PostMapping("/admin/appointments") public ApiResponse<Map<String,Object>> saveAppointment(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("saveAppointment", null, c, r); }
    @GetMapping("/admin/roles") public ApiResponse<PageResponse> searchRoles(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("roles", keyword, page, size, r); }
    @PutMapping("/admin/roles/{roleCode}") public ApiResponse<Map<String,Object>> updateRole(@PathVariable String roleCode, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateRole", roleCode, c, r); }
    @GetMapping("/admin/user-roles") public ApiResponse<PageResponse> searchUserRoles(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("user-roles", keyword, page, size, r); }
    @PostMapping("/admin/user-roles") public ApiResponse<Map<String,Object>> assignUserRole(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("assignUserRole", null, c, r); }
    @DeleteMapping("/admin/user-roles/{assignmentId}") public ApiResponse<Map<String,Object>> revokeUserRole(@PathVariable String assignmentId, @RequestBody(required=false) CommandRequest c, HttpServletRequest r) { return command("revokeUserRole", assignmentId, c == null ? new CommandRequest(Map.of("reason","회수"), "회수") : c, r); }
    @GetMapping("/admin/permissions") public ApiResponse<PageResponse> searchPermissions(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("permissions", keyword, page, size, r); }
    @PutMapping("/admin/permissions") public ApiResponse<Map<String,Object>> savePermissions(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("savePermissions", null, c, r); }
    @GetMapping("/admin/menus") public ApiResponse<PageResponse> searchMenus(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("menus", keyword, page, size, r); }
    @PutMapping("/admin/menus/{menuId}") public ApiResponse<Map<String,Object>> updateMenu(@PathVariable String menuId, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateMenu", menuId, c, r); }
    @GetMapping("/admin/code-groups") public ApiResponse<PageResponse> searchCodeGroups(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("code-groups", keyword, page, size, r); }
    @PostMapping("/admin/code-groups") public ApiResponse<Map<String,Object>> createCodeGroup(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("createCodeGroup", null, c, r); }
    @GetMapping("/admin/code-groups/{groupId}/codes") public ApiResponse<PageResponse> searchCodeDetails(@PathVariable String groupId, @RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("code-details", keyword == null ? groupId : keyword, page, size, r); }
    @PutMapping("/admin/code-groups/{groupId}/codes/{codeValue}") public ApiResponse<Map<String,Object>> updateCodeDetail(@PathVariable String groupId, @PathVariable String codeValue, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { c.values().put("groupId", groupId); return command("updateCodeDetail", codeValue, c, r); }
    @GetMapping("/admin/settings") public ApiResponse<PageResponse> searchSettings(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("settings", keyword, page, size, r); }
    @PutMapping("/admin/settings/{settingKey}") public ApiResponse<Map<String,Object>> updateSetting(@PathVariable String settingKey, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateSetting", settingKey, c, r); }
    @GetMapping("/admin/base-years") public ApiResponse<PageResponse> searchBaseYears(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("base-years", keyword, page, size, r); }
    @PutMapping("/admin/base-years/{year}") public ApiResponse<Map<String,Object>> updateBaseYear(@PathVariable String year, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateBaseYear", year, c, r); }
    @GetMapping("/admin/file-policies") public ApiResponse<PageResponse> searchFilePolicies(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("file-policies", keyword, page, size, r); }
    @PutMapping("/admin/file-policies/{businessCode}") public ApiResponse<Map<String,Object>> updateFilePolicy(@PathVariable String businessCode, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateFilePolicy", businessCode, c, r); }
    @GetMapping("/files/attachments") public ApiResponse<PageResponse> searchAttachments(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("attachments", keyword, page, size, r); }
    @PostMapping("/files/attachments") public ApiResponse<Map<String,Object>> uploadAttachment(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("uploadAttachment", null, c, r); }
    @DeleteMapping("/files/attachments/{fileId}") public ApiResponse<Map<String,Object>> deleteAttachment(@PathVariable String fileId, @RequestBody(required=false) CommandRequest c, HttpServletRequest r) { return command("deleteAttachment", fileId, c == null ? new CommandRequest(Map.of("reason","삭제"), "삭제") : c, r); }
    @GetMapping("/excel/templates") public ApiResponse<PageResponse> searchExcelTemplates(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("templates", keyword, page, size, r); }
    @PostMapping("/excel/templates") public ApiResponse<Map<String,Object>> createExcelTemplate(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("createExcelTemplate", null, c, r); }
    @PostMapping("/excel/uploads") public ApiResponse<Map<String,Object>> uploadExcel(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("uploadExcel", null, c, r); }
    @GetMapping("/excel/uploads/{uploadId}") public ApiResponse<PageResponse> getExcelUpload(@PathVariable String uploadId, HttpServletRequest r) { return list("uploads", uploadId, 0, 1, r); }
    @PostMapping("/excel/downloads") public ApiResponse<Map<String,Object>> createExcelDownload(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("createExcelDownload", null, c, r); }
    @GetMapping("/security/privacy-policies") public ApiResponse<PageResponse> searchPrivacyPolicies(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("privacy-policies", keyword, page, size, r); }
    @PutMapping("/security/privacy-policies/{fieldKey}") public ApiResponse<Map<String,Object>> updatePrivacyPolicy(@PathVariable String fieldKey, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updatePrivacyPolicy", fieldKey, c, r); }
    @GetMapping("/security/privacy-audits") public ApiResponse<PageResponse> searchPrivacyAudits(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("privacy-audits", keyword, page, size, r); }
    @GetMapping("/security/sessions") public ApiResponse<PageResponse> searchActiveSessions(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("sessions", keyword, page, size, r); }
    @PostMapping("/security/sessions/{sessionId}/terminate") public ApiResponse<Map<String,Object>> terminateSession(@PathVariable String sessionId, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("terminateSession", sessionId, c, r); }
    @GetMapping("/security/session-history") public ApiResponse<PageResponse> searchSessionHistory(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("session-history", keyword, page, size, r); }
    @GetMapping("/security/audit-logs") public ApiResponse<PageResponse> searchAuditLogs(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("audit-logs", keyword, page, size, r); }
    @GetMapping("/operations/batch-definitions") public ApiResponse<PageResponse> searchBatchDefinitions(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("batch-definitions", keyword, page, size, r); }
    @PutMapping("/operations/batch-definitions/{batchId}") public ApiResponse<Map<String,Object>> updateBatchDefinition(@PathVariable String batchId, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("updateBatchDefinition", batchId, c, r); }
    @GetMapping("/operations/batch-runs") public ApiResponse<PageResponse> searchBatchRuns(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, HttpServletRequest r) { return list("batch-runs", keyword, page, size, r); }
    @PostMapping("/operations/batch-runs") public ApiResponse<Map<String,Object>> startBatchRun(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("startBatchRun", null, c, r); }
    @PostMapping("/operations/batch-runs/{runId}/stop") public ApiResponse<Map<String,Object>> stopBatchRun(@PathVariable String runId, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("stopBatchRun", runId, c, r); }
    @PostMapping("/operations/batch-runs/{runId}/retry") public ApiResponse<Map<String,Object>> retryBatchRun(@PathVariable String runId, @Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("retryBatchRun", runId, c, r); }
    @GetMapping("/operations/batch-runs/{runId}/results") public ApiResponse<PageResponse> getBatchRunResult(@PathVariable String runId, HttpServletRequest r) { return list("batch-runs", runId, 0, 1, r); }
    @PostMapping("/integration/korus/sync") public ApiResponse<Map<String,Object>> syncKorusSnapshots(@Valid @RequestBody CommandRequest c, HttpServletRequest r) { return command("syncKorusSnapshots", null, c, r); }

    private ApiResponse<PageResponse> list(String resource, String keyword, int page, int size, HttpServletRequest request) {
        PageResponse response = service.list(resource, keyword, page, size);
        int responsePage = Math.max(0, page);
        int responseSize = Math.max(1, Math.min(size, 100));
        return ApiResponse.ok(new PageResponse(response.items(), responsePage, responseSize, response.total()), requestId(request));
    }

    private ApiResponse<Map<String, Object>> command(String action, String id, CommandRequest command, HttpServletRequest request) {
        return ApiResponse.ok(service.handle(action, id, command, requestId(request)), requestId(request));
    }

    private String requestId(HttpServletRequest request) {
        return RequestIdFilter.currentRequestId();
    }
}
