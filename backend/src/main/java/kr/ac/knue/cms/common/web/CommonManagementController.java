package kr.ac.knue.cms.common.web;

import jakarta.servlet.http.HttpServletRequest;
import kr.ac.knue.cms.common.api.ApiResponse;
import kr.ac.knue.cms.common.api.MutationResult;
import kr.ac.knue.cms.common.api.PagedResult;
import kr.ac.knue.cms.common.auth.AuthorizationService;
import kr.ac.knue.cms.common.config.RequestContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
public class CommonManagementController {
    private final CommonManagementService service;
    private final AuthorizationService authorizationService;
    private final RequestContext requestContext;

    public CommonManagementController(CommonManagementService service, AuthorizationService authorizationService, RequestContext requestContext) {
        this.service = service;
        this.authorizationService = authorizationService;
        this.requestContext = requestContext;
    }

    @GetMapping("/api/admin/users")
    public ApiResponse<PagedResult<Map<String, Object>>> listUsers(@RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "20") int size,
                                                                   @RequestParam(required = false) String keyword,
                                                                   @RequestParam(required = false) String filter,
                                                                   HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return ok(service.users(page, size, keyword, filter), request);
    }

    @PatchMapping("/api/admin/users/{userId}/system-use")
    public ApiResponse<MutationResult> updateUserSystemUse(@PathVariable UUID userId,
                                                           @RequestBody Map<String, Object> body,
                                                           HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        boolean enabled = Boolean.parseBoolean(String.valueOf(body.getOrDefault("systemEnabled", body.getOrDefault("enabled", "false"))));
        return ok(service.updateUserSystemUse(userId, enabled, actor(request), requestId(request)), request);
    }

    @GetMapping("/api/admin/roles")
    public ApiResponse<PagedResult<Map<String, Object>>> listRoles(@RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "20") int size,
                                                                   HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return ok(service.roles(page, size), request);
    }

    @PutMapping("/api/admin/roles/{roleCode}")
    public ApiResponse<MutationResult> updateRole(@PathVariable String roleCode,
                                                  @RequestBody Map<String, Object> body,
                                                  HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return ok(service.updateRole(roleCode, body, actor(request), requestId(request)), request);
    }

    @GetMapping("/api/admin/organizations")
    public ApiResponse<PagedResult<Map<String, Object>>> listOrganizations(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("organizations", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/organizations/{organizationCode}/relationships")
    public ApiResponse<MutationResult> updateOrganizationRelationship(@PathVariable String organizationCode, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return ok(service.patchRecord("organizations", organizationCode, body, actor(request), requestId(request)), request);
    }

    @GetMapping("/api/admin/appointments")
    public ApiResponse<PagedResult<Map<String, Object>>> listAppointments(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("appointments", page, size, keyword, filter, request);
    }

    @PostMapping("/api/admin/appointments")
    public ApiResponse<MutationResult> createAppointment(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("appointments", body, request);
    }

    @GetMapping("/api/admin/user-roles")
    public ApiResponse<PagedResult<Map<String, Object>>> listUserRoles(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("user-roles", page, size, keyword, filter, request);
    }

    @PostMapping("/api/admin/user-roles")
    public ApiResponse<MutationResult> assignUserRole(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("user-roles", body, request);
    }

    @GetMapping("/api/admin/menu-permissions")
    public ApiResponse<PagedResult<Map<String, Object>>> listMenuPermissions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("menu-permissions", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/menu-permissions")
    public ApiResponse<MutationResult> saveMenuPermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("menu-permissions", body, request);
    }

    @GetMapping("/api/admin/feature-permissions")
    public ApiResponse<PagedResult<Map<String, Object>>> listFeaturePermissions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("feature-permissions", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/feature-permissions")
    public ApiResponse<MutationResult> saveFeaturePermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("feature-permissions", body, request);
    }

    @GetMapping("/api/admin/data-scope-permissions")
    public ApiResponse<PagedResult<Map<String, Object>>> listDataScopePermissions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("data-scope-permissions", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/data-scope-permissions")
    public ApiResponse<MutationResult> saveDataScopePermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("data-scope-permissions", body, request);
    }

    @GetMapping("/api/admin/period-permissions")
    public ApiResponse<PagedResult<Map<String, Object>>> listPeriodPermissions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("period-permissions", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/period-permissions")
    public ApiResponse<MutationResult> savePeriodPermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("period-permissions", body, request);
    }

    @GetMapping("/api/admin/menu-structure")
    public ApiResponse<PagedResult<Map<String, Object>>> getMenuStructure(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("menu-structure", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/menu-structure/order")
    public ApiResponse<MutationResult> reorderMenuStructure(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("menu-structure", body, request);
    }

    @GetMapping("/api/admin/menu-items")
    public ApiResponse<PagedResult<Map<String, Object>>> listMenuItems(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("menu-items", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/menu-items/{menuId}")
    public ApiResponse<MutationResult> updateMenuItem(@PathVariable String menuId, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return ok(service.patchRecord("menu-items", menuId, body, actor(request), requestId(request)), request);
    }

    @GetMapping("/api/admin/code-groups")
    public ApiResponse<PagedResult<Map<String, Object>>> listCodeGroups(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("code-groups", page, size, keyword, filter, request);
    }

    @PostMapping("/api/admin/code-groups")
    public ApiResponse<MutationResult> createCodeGroup(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("code-groups", body, request);
    }

    @GetMapping("/api/admin/code-groups/{groupId}/codes")
    public ApiResponse<PagedResult<Map<String, Object>>> listCodes(@PathVariable String groupId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("codes:" + groupId, page, size, keyword, filter, request);
    }

    @PostMapping("/api/admin/code-groups/{groupId}/codes")
    public ApiResponse<MutationResult> createCode(@PathVariable String groupId, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("codes:" + groupId, body, request);
    }

    @GetMapping("/api/admin/system-settings")
    public ApiResponse<PagedResult<Map<String, Object>>> listSystemSettings(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("system-settings", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/system-settings/{settingKey}")
    public ApiResponse<MutationResult> updateSystemSetting(@PathVariable String settingKey, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return ok(service.patchRecord("system-settings", settingKey, body, actor(request), requestId(request)), request);
    }

    @GetMapping("/api/admin/base-years")
    public ApiResponse<PagedResult<Map<String, Object>>> getBaseYears(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("base-years", page, size, keyword, filter, request);
    }

    @PutMapping("/api/admin/base-years")
    public ApiResponse<MutationResult> updateBaseYears(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("base-years", body, request);
    }

    @GetMapping("/api/evaluation/areas")
    public ApiResponse<PagedResult<Map<String, Object>>> listEvaluationAreas(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("evaluation-areas", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/areas")
    public ApiResponse<MutationResult> createEvaluationArea(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("evaluation-areas", body, request);
    }

    @GetMapping("/api/evaluation/items")
    public ApiResponse<PagedResult<Map<String, Object>>> listEvaluationItems(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("evaluation-items", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/items")
    public ApiResponse<MutationResult> createEvaluationItem(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("evaluation-items", body, request);
    }

    @GetMapping("/api/evaluation/elements")
    public ApiResponse<PagedResult<Map<String, Object>>> listEvaluationElements(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("evaluation-elements", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/elements")
    public ApiResponse<MutationResult> createEvaluationElement(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("evaluation-elements", body, request);
    }

    @GetMapping("/api/evaluation/management-items")
    public ApiResponse<PagedResult<Map<String, Object>>> listManagementItems(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("management-items", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/management-items")
    public ApiResponse<MutationResult> createManagementItem(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("management-items", body, request);
    }

    @GetMapping("/api/evaluation/score-rules")
    public ApiResponse<PagedResult<Map<String, Object>>> listScoreRules(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("score-rules", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/score-rules")
    public ApiResponse<MutationResult> createScoreRule(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("score-rules", body, request);
    }

    @GetMapping("/api/evaluation/allocation-rates")
    public ApiResponse<PagedResult<Map<String, Object>>> listAllocationRates(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("allocation-rates", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/allocation-rates")
    public ApiResponse<MutationResult> createAllocationRate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("allocation-rates", body, request);
    }

    @GetMapping("/api/evaluation/formula-versions")
    public ApiResponse<PagedResult<Map<String, Object>>> listFormulaVersions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("formula-versions", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/formula-versions")
    public ApiResponse<MutationResult> createFormulaVersion(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("formula-versions", body, request);
    }

    @GetMapping("/api/evaluation/evaluation-dates")
    public ApiResponse<PagedResult<Map<String, Object>>> listEvaluationDates(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("evaluation-dates", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/evaluation-dates")
    public ApiResponse<MutationResult> createEvaluationDate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("evaluation-dates", body, request);
    }

    @GetMapping("/api/evaluation/input-periods")
    public ApiResponse<PagedResult<Map<String, Object>>> listInputPeriods(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("input-periods", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/input-periods")
    public ApiResponse<MutationResult> createInputPeriod(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("input-periods", body, request);
    }

    @GetMapping("/api/evaluation/modification-periods")
    public ApiResponse<PagedResult<Map<String, Object>>> listModificationPeriods(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("modification-periods", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/modification-periods")
    public ApiResponse<MutationResult> createModificationPeriod(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("modification-periods", body, request);
    }

    @GetMapping("/api/evaluation/objection-periods")
    public ApiResponse<PagedResult<Map<String, Object>>> listObjectionPeriods(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("objection-periods", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/objection-periods")
    public ApiResponse<MutationResult> createObjectionPeriod(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("objection-periods", body, request);
    }

    @GetMapping("/api/evaluation/result-periods")
    public ApiResponse<PagedResult<Map<String, Object>>> listResultPeriods(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("result-periods", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/result-periods")
    public ApiResponse<MutationResult> createResultPeriod(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("result-periods", body, request);
    }

    @GetMapping("/api/evaluation/chair-confirmation-periods")
    public ApiResponse<PagedResult<Map<String, Object>>> listChairConfirmationPeriods(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return records("chair-confirmation-periods", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/chair-confirmation-periods")
    public ApiResponse<MutationResult> createChairConfirmationPeriod(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R04", "R09");
        return save("chair-confirmation-periods", body, request);
    }

    @GetMapping("/api/evaluation/exception-periods")
    public ApiResponse<PagedResult<Map<String, Object>>> listExceptionPeriods(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R03", "R04", "R09");
        return records("exception-periods", page, size, keyword, filter, request);
    }

    @PostMapping("/api/evaluation/exception-periods")
    public ApiResponse<MutationResult> createExceptionPeriod(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R03", "R04", "R09");
        return save("exception-periods", body, request);
    }

    @GetMapping("/api/operations/status-codes")
    public ApiResponse<PagedResult<Map<String, Object>>> listStatusCodes(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("status-codes", page, size, keyword, filter, request);
    }

    @PostMapping("/api/operations/status-codes")
    public ApiResponse<MutationResult> createStatusCodeVersion(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("status-codes", body, request);
    }

    @GetMapping("/api/operations/state-transitions")
    public ApiResponse<PagedResult<Map<String, Object>>> listStateTransitions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String filter, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return records("state-transitions", page, size, keyword, filter, request);
    }

    @PostMapping("/api/operations/state-transitions")
    public ApiResponse<MutationResult> createStateTransition(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        authorizationService.requireAny(requestContext.role(request), "R09");
        return save("state-transitions", body, request);
    }

    private ApiResponse<PagedResult<Map<String, Object>>> records(String resourceType, int page, int size, String keyword, String filter, HttpServletRequest request) {
        return ok(service.records(resourceType, page, size, keyword, filter), request);
    }

    private ApiResponse<MutationResult> save(String resourceType, Map<String, Object> body, HttpServletRequest request) {
        return ok(service.saveRecord(resourceType, body, actor(request), requestId(request)), request);
    }

    private <T> ApiResponse<T> ok(T data, HttpServletRequest request) {
        return ApiResponse.ok(data, requestContext.requestId(request));
    }

    private String requestId(HttpServletRequest request) {
        return requestContext.requestId(request);
    }

    private String actor(HttpServletRequest request) {
        return requestContext.actor(request);
    }
}
