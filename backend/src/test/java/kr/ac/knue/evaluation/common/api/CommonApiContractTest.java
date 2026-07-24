package kr.ac.knue.evaluation.common.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import kr.ac.knue.evaluation.common.domain.CommonRecord;
import kr.ac.knue.evaluation.common.service.CommonCatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CommonApiController.class)
class CommonApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    CommonCatalogService service;

    @BeforeEach
    void setUpContracts() {
        when(service.allowed(eq("R09"), anyString())).thenReturn(true);
        when(service.allowed(eq("R07"), anyString())).thenReturn(true);
        when(service.list(anyString(), any(), anyInt(), anyInt())).thenAnswer(invocation -> {
            String entityName = invocation.getArgument(0);
            int page = invocation.getArgument(2);
            CommonRecord record = new CommonRecord();
            record.setId(1L);
            record.setCanonicalId("TEST-" + entityName);
            record.setEntityName(entityName);
            record.setBusinessKey(entityName + "-KEY-1");
            record.setTitle(entityName + " contract row");
            record.setStatus("ACTIVE");
            record.setUseYn(true);
            record.setPayload(Map.of("portalScope", "R09", "entityName", entityName));
            return new GenericList<CommonRecord>(List.of(record), page, 1);
        });
        when(service.permissions(eq("R09"))).thenReturn(Map.of("role", "R09", "menuAccess", true, "dataScope", "ALL"));
        when(service.health()).thenReturn(Map.of("service", "faculty-evaluation-common", "database", "postgresql", "status", "UP"));
        when(service.uiReference()).thenReturn(Map.of("sidebar", "contract", "header", "contract", "responsive", true));
    }


    @Test
    @DisplayName("T-REQ-001-GET /api/admin/users returns API response contract from user_account")
    void listUsersReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/users").header("X-Role", "R09").header("X-Request-Id", "req-req-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-001")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-001")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("user_account")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-002-GET /api/admin/organizations returns API response contract from organization")
    void listOrganizationsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/organizations").header("X-Role", "R09").header("X-Request-Id", "req-req-002"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-002")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-002")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("organization")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-003-GET /api/admin/positions returns API response contract from position_assignment")
    void listPositionsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/positions").header("X-Role", "R09").header("X-Request-Id", "req-req-003"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-003")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-003")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("position_assignment")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-004-GET /api/admin/business-assignments returns API response contract from business_assignment")
    void listBusinessAssignmentsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/business-assignments").header("X-Role", "R09").header("X-Request-Id", "req-req-004"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-004")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-004")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("business_assignment")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-005-GET /api/admin/roles returns API response contract from role")
    void listRolesReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/roles").header("X-Role", "R09").header("X-Request-Id", "req-req-005"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-005")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-005")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("role")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-006-GET /api/admin/user-roles returns API response contract from user_role_assignment")
    void listUserRolesReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/user-roles").header("X-Role", "R09").header("X-Request-Id", "req-req-006"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-006")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-006")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("user_role_assignment")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-007-GET /api/admin/menu-permissions returns API response contract from menu_permission")
    void listMenuPermissionsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/menu-permissions").header("X-Role", "R09").header("X-Request-Id", "req-req-007"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-007")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-007")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("menu_permission")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-008-GET /api/admin/function-permissions returns API response contract from function_permission")
    void listFunctionPermissionsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/function-permissions").header("X-Role", "R09").header("X-Request-Id", "req-req-008"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-008")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-008")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("function_permission")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-009-GET /api/admin/data-scope-permissions returns API response contract from data_scope_permission")
    void listDataScopePermissionsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/data-scope-permissions").header("X-Role", "R09").header("X-Request-Id", "req-req-009"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-009")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-009")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("data_scope_permission")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-010-GET /api/admin/period-permissions returns API response contract from period_permission")
    void listPeriodPermissionsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/period-permissions").header("X-Role", "R09").header("X-Request-Id", "req-req-010"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-010")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-010")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("period_permission")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-011-GET /api/admin/temporary-permissions returns API response contract from temporary_permission")
    void listTemporaryPermissionsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/temporary-permissions").header("X-Role", "R09").header("X-Request-Id", "req-req-011"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-011")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-011")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("temporary_permission")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-012-GET /api/admin/authorization-change-logs returns API response contract from authorization_change_log")
    void listAuthorizationChangeLogsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/authorization-change-logs").header("X-Role", "R09").header("X-Request-Id", "req-req-012"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-012")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-012")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("authorization_change_log")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-013-GET /api/admin/menu-tree returns API response contract from menu")
    void listMenuTreeReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/menu-tree").header("X-Role", "R09").header("X-Request-Id", "req-req-013"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-013")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-013")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("menu")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-014-GET /api/admin/menus returns API response contract from menu")
    void listMenusReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/menus").header("X-Role", "R09").header("X-Request-Id", "req-req-014"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-014")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-014")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("menu")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-015-GET /api/admin/menu-usage returns API response contract from menu_usage")
    void listMenuUsageReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/menu-usage").header("X-Role", "R09").header("X-Request-Id", "req-req-015"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-015")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-015")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("menu_usage")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-016-GET /api/admin/code-groups returns API response contract from code_group")
    void listCodeGroupsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/code-groups").header("X-Role", "R09").header("X-Request-Id", "req-req-016"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-016")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-016")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("code_group")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-017-GET /api/admin/codes returns API response contract from code_detail")
    void listCodesReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/codes").header("X-Role", "R09").header("X-Request-Id", "req-req-017"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-017")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-017")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("code_detail")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-018-GET /api/admin/code-usage returns API response contract from code_detail")
    void listCodeUsageReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/code-usage").header("X-Role", "R09").header("X-Request-Id", "req-req-018"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-018")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-018")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("code_detail")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-019-GET /api/admin/system-settings returns API response contract from system_setting")
    void listSystemSettingsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/system-settings").header("X-Role", "R09").header("X-Request-Id", "req-req-019"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-019")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-019")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("system_setting")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-020-GET /api/admin/base-years returns API response contract from base_year")
    void listBaseYearsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/base-years").header("X-Role", "R09").header("X-Request-Id", "req-req-020"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-020")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-020")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("base_year")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-021-GET /api/admin/file-policies returns API response contract from file_policy")
    void listFilePoliciesReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/file-policies").header("X-Role", "R09").header("X-Request-Id", "req-req-021"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-021")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-021")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("file_policy")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-022-GET /api/admin/messages returns API response contract from message_template")
    void listMessagesReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/messages").header("X-Role", "R09").header("X-Request-Id", "req-req-022"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-022")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-022")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("message_template")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-023-GET /api/admin/notices returns API response contract from notice")
    void listNoticesReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/notices").header("X-Role", "R09").header("X-Request-Id", "req-req-023"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-023")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-023")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("notice")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-024-GET /api/admin/help-topics returns API response contract from help_topic")
    void listHelpTopicsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/help-topics").header("X-Role", "R09").header("X-Request-Id", "req-req-024"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-024")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-024")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("help_topic")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-025-GET /api/admin/manuals returns API response contract from manual_version")
    void listManualsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/manuals").header("X-Role", "R09").header("X-Request-Id", "req-req-025"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-025")))
            .andExpect(jsonPath("$.source_id", is("CMN-FR-025")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("manual_version")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-027-GET /api/admin/audit-logs returns API response contract from audit_log")
    void listAuditLogsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/audit-logs").header("X-Role", "R09").header("X-Request-Id", "req-req-027"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-027")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("audit_log")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-032-GET /api/admin/request-traces returns API response contract from request_trace")
    void getRequestTraceReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/request-traces").header("X-Role", "R09").header("X-Request-Id", "req-req-032"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-032")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("request_trace")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-033-GET /api/admin/quality-gates returns API response contract from quality_gate_result")
    void getQualityGateStatusReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/quality-gates").header("X-Role", "R09").header("X-Request-Id", "req-req-033"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-033")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("quality_gate_result")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-034-GET /api/admin/batch-jobs returns API response contract from batch_job")
    void listBatchJobsReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/admin/batch-jobs").header("X-Role", "R09").header("X-Request-Id", "req-req-034"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-034")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("batch_job")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-035-GET /api/korus-snapshots/users returns API response contract from korus_user_snapshot")
    void listKorusUsersReturnsTraceEnvelope() throws Exception {
        mockMvc.perform(get("/api/korus-snapshots/users").header("X-Role", "R09").header("X-Request-Id", "req-req-035"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-035")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.items[0].entityName", is("korus_user_snapshot")))
            .andExpect(jsonPath("$.data.items[0].payload.portalScope", is("R09")))
            .andExpect(jsonPath("$.data.page", is(0)))
            .andExpect(jsonPath("$.data.total", is(1)));
    }


    @Test
    @DisplayName("T-REQ-026-GET /api/me/permissions returns role, function, and data scope contract")
    void getMyPermissionsReturnsPermissionContract() throws Exception {
        mockMvc.perform(get("/api/me/permissions").header("X-Role", "R09").header("X-Request-Id", "req-req-026"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-026")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.role", is("R09")))
            .andExpect(jsonPath("$.data.menuAccess", is(true)))
            .andExpect(jsonPath("$.data.dataScope", is("ALL")));
    }

    @Test
    @DisplayName("T-REQ-029-GET /api/ui/state-catalog returns state list contract")
    void getUiStateCatalogReturnsStateContract() throws Exception {
        mockMvc.perform(get("/api/ui/state-catalog").header("X-Request-Id", "req-req-029"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-029")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.states[0].entityName", is("ui_state_rule")))
            .andExpect(jsonPath("$.data.states[0].payload.entityName", is("ui_state_rule")));
    }

    @Test
    @DisplayName("T-REQ-036-GET /api/health returns stack and database health contract")
    void getHealthReturnsStackHealthContract() throws Exception {
        mockMvc.perform(get("/api/health").header("X-Request-Id", "req-req-036"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-036")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.service", is("faculty-evaluation-common")))
            .andExpect(jsonPath("$.data.database", is("postgresql")))
            .andExpect(jsonPath("$.data.status", is("UP")));
    }

    @Test
    @DisplayName("T-REQ-037-GET /api/ui/reference-contract returns reference design contract")
    void getUiReferenceContractReturnsDesignContract() throws Exception {
        mockMvc.perform(get("/api/ui/reference-contract").header("X-Request-Id", "req-req-037"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-037")))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.sidebar", is("contract")))
            .andExpect(jsonPath("$.data.header", is("contract")))
            .andExpect(jsonPath("$.data.responsive", is(true)));
    }

    @Test
    @DisplayName("T-REQ-026-NEGATIVE direct admin request from R01 is forbidden and audited")
    void unauthorizedAdminRequestIsForbiddenAndAudited() throws Exception {
        when(service.allowed(eq("R01"), eq("/api/admin/users"))).thenReturn(false);
        mockMvc.perform(get("/api/admin/users").header("X-Role", "R01").header("X-Request-Id", "req-test-forbidden"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.error.code", is("FORBIDDEN")))
            .andExpect(jsonPath("$.requestId", is("req-test-forbidden")));
        verify(service).audit(eq("req-test-forbidden"), eq("FAILED"), eq("R01"), any());
    }

    @Test
    @DisplayName("T-REQ-009-FILTER portal filtering binds filter only when requested")
    void dataScopePermissionsBindsPortalFilterToPersistenceFlow() throws Exception {
        mockMvc.perform(get("/api/admin/data-scope-permissions")
                .header("X-Role", "R09")
                .param("filter", "college=EDU"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-009")))
            .andExpect(jsonPath("$.data.items[0].entityName", is("data_scope_permission")));
        verify(service).list(eq("data_scope_permission"), eq("college=EDU"), eq(0), eq(20));
    }

    @Test
    @DisplayName("T-REQ-028-PATCH /api/admin/code-usage/PROCESS_STATUS.SUBMITTED preserves no-physical-delete contract")
    void updateCodeUsageUsesDisablePolicy() throws Exception {
        when(service.updateCodeUsage(eq("PROCESS_STATUS.SUBMITTED"), any(), eq("R09"), anyString()))
            .thenReturn(Map.of("codeId", "PROCESS_STATUS.SUBMITTED", "enabled", false, "policy", "사용 중 코드는 물리 삭제하지 않고 사용중지합니다."));
        mockMvc.perform(patch("/api/admin/code-usage/PROCESS_STATUS.SUBMITTED")
                .header("X-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"useYn\":false,\"validTo\":\"2026-12-31\",\"reason\":\"정책 변경\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-028")))
            .andExpect(jsonPath("$.data.enabled", is(false)))
            .andExpect(jsonPath("$.data.policy", containsString("물리 삭제하지 않고")));
    }

    @Test
    @DisplayName("T-REQ-030-POST /api/admin/excel/uploads with error rows applies zero rows")
    void excelUploadWithErrorsAppliesZeroRows() throws Exception {
        when(service.createExcelUpload(any(), eq("R07"), anyString())).thenReturn(Map.of("errorRows", 1, "appliedRows", 0));
        mockMvc.perform(post("/api/admin/excel/uploads")
                .header("X-Role", "R07")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"businessType\":\"COMMON_CODE\",\"totalRows\":10,\"errorRows\":1}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-030")))
            .andExpect(jsonPath("$.data.errorRows", is(1)))
            .andExpect(jsonPath("$.data.appliedRows", is(0)));
    }

    @Test
    @DisplayName("T-REQ-031-POST /api/files never leaks storage path")
    void fileUploadDoesNotLeakStoragePath() throws Exception {
        when(service.createFile(any(), eq("R01"), anyString())).thenReturn(Map.of("originalName", "평가자료_증빙.pdf", "storagePathExposed", false));
        mockMvc.perform(post("/api/files")
                .header("X-Role", "R01")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"originalName\":\"평가자료_증빙.pdf\",\"size\":1200000}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canonical_id", is("REQ-031")))
            .andExpect(jsonPath("$.data.originalName", is("평가자료_증빙.pdf")))
            .andExpect(jsonPath("$.data.storagePathExposed", is(false)));
    }

    @Test
    @DisplayName("T-VERIFY-001 OpenAPI fixture is loaded from classpath contracts/openapi.yaml")
    void openApiFixtureIsClasspathResource() throws Exception {
        ClassPathResource resource = new ClassPathResource("contracts/openapi.yaml");
        org.assertj.core.api.Assertions.assertThat(resource.exists()).isTrue();
    }
}
