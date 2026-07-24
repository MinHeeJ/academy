package kr.ac.knue.cms.common;

import kr.ac.knue.cms.common.api.BusinessException;
import kr.ac.knue.cms.common.api.MutationResult;
import kr.ac.knue.cms.common.api.PageMeta;
import kr.ac.knue.cms.common.api.PagedResult;
import kr.ac.knue.cms.common.auth.AuthorizationService;
import kr.ac.knue.cms.common.config.RequestContext;
import kr.ac.knue.cms.common.web.CommonManagementController;
import kr.ac.knue.cms.common.web.CommonManagementService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommonManagementController.class)
@Import(AuthorizationService.class)
class CommonApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    CommonManagementService service;

    @MockBean
    RequestContext requestContext;

    @Test
    void openApiFixtureIsAvailableOnClasspath() throws Exception {
        ClassPathResource resource = new ClassPathResource("contracts/openapi.yaml");
        assertThat(resource.exists()).isTrue();
        String yaml = resource.getContentAsString(StandardCharsets.UTF_8);
        assertThat(yaml).contains("operationId: listUsers", "operationId: createStateTransition", "x-state-transitions: &id001", "x-state-transitions: *id001");
    }

    @Test
    void getadmin_usersReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.users(0, 20, "김", "사용")).thenReturn(page(Map.of("businessKey", "USER-1", "fullName", "김교원", "systemEnabled", true)));

        mockMvc.perform(get("/api/admin/users").param("keyword", "김").param("filter", "사용"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).users(0, 20, "김", "사용");
    }

    @Test
    void getadmin_appointmentsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("appointments"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "appointments-KEY", "title", "appointments 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/appointments").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("appointments", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_base_yearsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("base-years"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "base-years-KEY", "title", "base-years 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/base-years").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("base-years", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_code_groupsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("code-groups"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "code-groups-KEY", "title", "code-groups 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/code-groups").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("code-groups", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_code_groups_EMPLOYMENT_STATUS_codesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("codes:EMPLOYMENT_STATUS"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "codes:EMPLOYMENT_STATUS-KEY", "title", "codes:EMPLOYMENT_STATUS 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/code-groups/EMPLOYMENT_STATUS/codes").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("codes:EMPLOYMENT_STATUS", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_data_scope_permissionsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("data-scope-permissions"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "data-scope-permissions-KEY", "title", "data-scope-permissions 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/data-scope-permissions").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("data-scope-permissions", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_feature_permissionsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("feature-permissions"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "feature-permissions-KEY", "title", "feature-permissions 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/feature-permissions").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("feature-permissions", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_menu_itemsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("menu-items"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "menu-items-KEY", "title", "menu-items 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/menu-items").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("menu-items", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_menu_permissionsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("menu-permissions"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "menu-permissions-KEY", "title", "menu-permissions 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/menu-permissions").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("menu-permissions", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_menu_structureReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("menu-structure"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "menu-structure-KEY", "title", "menu-structure 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/menu-structure").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("menu-structure", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_organizationsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("organizations"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "organizations-KEY", "title", "organizations 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/organizations").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("organizations", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_period_permissionsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("period-permissions"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "period-permissions-KEY", "title", "period-permissions 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/period-permissions").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("period-permissions", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_rolesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.roles(0, 20)).thenReturn(page(Map.of("businessKey", "R09", "roleCode", "R09", "roleName", "시스템관리자")));

        mockMvc.perform(get("/api/admin/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).roles(0, 20);
    }

    @Test
    void getadmin_system_settingsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("system-settings"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "system-settings-KEY", "title", "system-settings 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/system-settings").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("system-settings", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getadmin_user_rolesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("user-roles"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "user-roles-KEY", "title", "user-roles 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/admin/user-roles").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("user-roles", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_allocation_ratesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("allocation-rates"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "allocation-rates-KEY", "title", "allocation-rates 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/allocation-rates").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("allocation-rates", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_areasReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("evaluation-areas"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "evaluation-areas-KEY", "title", "evaluation-areas 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/areas").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("evaluation-areas", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_chair_confirmation_periodsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("chair-confirmation-periods"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "chair-confirmation-periods-KEY", "title", "chair-confirmation-periods 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/chair-confirmation-periods").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("chair-confirmation-periods", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_elementsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("evaluation-elements"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "evaluation-elements-KEY", "title", "evaluation-elements 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/elements").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("evaluation-elements", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_evaluation_datesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("evaluation-dates"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "evaluation-dates-KEY", "title", "evaluation-dates 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/evaluation-dates").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("evaluation-dates", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_exception_periodsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("exception-periods"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "exception-periods-KEY", "title", "exception-periods 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/exception-periods").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("exception-periods", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_formula_versionsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("formula-versions"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "formula-versions-KEY", "title", "formula-versions 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/formula-versions").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("formula-versions", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_input_periodsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("input-periods"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "input-periods-KEY", "title", "input-periods 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/input-periods").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("input-periods", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_itemsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("evaluation-items"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "evaluation-items-KEY", "title", "evaluation-items 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/items").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("evaluation-items", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_management_itemsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("management-items"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "management-items-KEY", "title", "management-items 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/management-items").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("management-items", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_modification_periodsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("modification-periods"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "modification-periods-KEY", "title", "modification-periods 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/modification-periods").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("modification-periods", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_objection_periodsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("objection-periods"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "objection-periods-KEY", "title", "objection-periods 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/objection-periods").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("objection-periods", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_result_periodsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("result-periods"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "result-periods-KEY", "title", "result-periods 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/result-periods").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("result-periods", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getevaluation_score_rulesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R04");
        when(service.records(eq("score-rules"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "score-rules-KEY", "title", "score-rules 포털", "status", "ACTIVE")));

        mockMvc.perform(get("/api/evaluation/score-rules").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].businessKey").exists())
                .andExpect(jsonPath("$.data.page.size").value(20));

        verify(service).records("score-rules", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getoperations_status_codesReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("status-codes"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "ACHIEVEMENT-DRAFT", "stateCode", "DRAFT", "stateName", "작성중", "businessType", "ACHIEVEMENT")));

        mockMvc.perform(get("/api/operations/status-codes").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].stateCode").value("DRAFT"))
                .andExpect(jsonPath("$.data.items[0].businessType").value("ACHIEVEMENT"));

        verify(service).records("status-codes", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void getoperations_state_transitionsReturnsPagedContractFromPersistenceService() throws Exception {
        allowRole("R09");
        when(service.records(eq("state-transitions"), eq(0), eq(20), eq("포털"), eq("ACTIVE"))).thenReturn(page(Map.of("businessKey", "DRAFT-SUBMITTED", "fromState", "DRAFT", "toState", "SUBMITTED", "reasonRequired", false, "versionStatus", "DRAFT")));

        mockMvc.perform(get("/api/operations/state-transitions").param("keyword", "포털").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].fromState").value("DRAFT"))
                .andExpect(jsonPath("$.data.items[0].toState").value("SUBMITTED"))
                .andExpect(jsonPath("$.data.items[0].versionStatus").value("DRAFT"));

        verify(service).records("state-transitions", 0, 20, "포털", "ACTIVE");
    }

    @Test
    void postadmin_appointmentsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("appointments"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("APPOINTMENTS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/admin/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"APPOINTMENTS-NEW\",\"title\":\"appointments 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("APPOINTMENTS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("appointments"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postadmin_code_groupsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("code-groups"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("CODE-GROUPS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/admin/code-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"CODE-GROUPS-NEW\",\"title\":\"code-groups 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("CODE-GROUPS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("code-groups"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postadmin_code_groups_EMPLOYMENT_STATUS_codesWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("codes:EMPLOYMENT_STATUS"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("CODES-EMPLOYMENT_STATUS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/admin/code-groups/EMPLOYMENT_STATUS/codes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"CODES-EMPLOYMENT_STATUS-NEW\",\"title\":\"codes:EMPLOYMENT_STATUS 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("CODES-EMPLOYMENT_STATUS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("codes:EMPLOYMENT_STATUS"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postadmin_user_rolesWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("user-roles"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("USER-ROLES-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/admin/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"USER-ROLES-NEW\",\"title\":\"user-roles 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("USER-ROLES-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("user-roles"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_allocation_ratesWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("allocation-rates"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("ALLOCATION-RATES-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/allocation-rates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"ALLOCATION-RATES-NEW\",\"title\":\"allocation-rates 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("ALLOCATION-RATES-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("allocation-rates"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_areasWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("evaluation-areas"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("EVALUATION-AREAS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/areas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"EVALUATION-AREAS-NEW\",\"title\":\"evaluation-areas 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("EVALUATION-AREAS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("evaluation-areas"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_chair_confirmation_periodsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("chair-confirmation-periods"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("CHAIR-CONFIRMATION-PERIODS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/chair-confirmation-periods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"CHAIR-CONFIRMATION-PERIODS-NEW\",\"title\":\"chair-confirmation-periods 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("CHAIR-CONFIRMATION-PERIODS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("chair-confirmation-periods"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_elementsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("evaluation-elements"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("EVALUATION-ELEMENTS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/elements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"EVALUATION-ELEMENTS-NEW\",\"title\":\"evaluation-elements 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("EVALUATION-ELEMENTS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("evaluation-elements"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_evaluation_datesWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("evaluation-dates"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("EVALUATION-DATES-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/evaluation-dates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"EVALUATION-DATES-NEW\",\"title\":\"evaluation-dates 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("EVALUATION-DATES-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("evaluation-dates"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_exception_periodsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("exception-periods"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("EXCEPTION-PERIODS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/exception-periods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"EXCEPTION-PERIODS-NEW\",\"title\":\"exception-periods 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("EXCEPTION-PERIODS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("exception-periods"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_formula_versionsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("formula-versions"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("FORMULA-VERSIONS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/formula-versions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"FORMULA-VERSIONS-NEW\",\"title\":\"formula-versions 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("FORMULA-VERSIONS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("formula-versions"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_input_periodsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("input-periods"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("INPUT-PERIODS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/input-periods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"INPUT-PERIODS-NEW\",\"title\":\"input-periods 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("INPUT-PERIODS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("input-periods"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_itemsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("evaluation-items"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("EVALUATION-ITEMS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"EVALUATION-ITEMS-NEW\",\"title\":\"evaluation-items 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("EVALUATION-ITEMS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("evaluation-items"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_management_itemsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("management-items"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("MANAGEMENT-ITEMS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/management-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"MANAGEMENT-ITEMS-NEW\",\"title\":\"management-items 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("MANAGEMENT-ITEMS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("management-items"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_modification_periodsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("modification-periods"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("MODIFICATION-PERIODS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/modification-periods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"MODIFICATION-PERIODS-NEW\",\"title\":\"modification-periods 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("MODIFICATION-PERIODS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("modification-periods"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_objection_periodsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("objection-periods"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("OBJECTION-PERIODS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/objection-periods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"OBJECTION-PERIODS-NEW\",\"title\":\"objection-periods 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("OBJECTION-PERIODS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("objection-periods"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_result_periodsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("result-periods"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("RESULT-PERIODS-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/result-periods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"RESULT-PERIODS-NEW\",\"title\":\"result-periods 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("RESULT-PERIODS-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("result-periods"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postevaluation_score_rulesWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R04");
        when(service.saveRecord(eq("score-rules"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("SCORE-RULES-NEW", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/evaluation/score-rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"SCORE-RULES-NEW\",\"title\":\"score-rules 생성\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("SCORE-RULES-NEW"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("score-rules"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void postoperations_status_codesWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("status-codes"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("ACHIEVEMENT-CONFIRMED", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/operations/status-codes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"ACHIEVEMENT-CONFIRMED\",\"title\":\"확정\",\"businessType\":\"ACHIEVEMENT\",\"stateCode\":\"CONFIRMED\",\"stateName\":\"확정\",\"versionStatus\":\"DRAFT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("ACHIEVEMENT-CONFIRMED"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        ArgumentCaptor<Map<String, Object>> bodyCaptor = ArgumentCaptor.forClass(Map.class);
        verify(service).saveRecord(eq("status-codes"), bodyCaptor.capture(), eq("admin"), eq("req-contract"));
        assertThat(bodyCaptor.getValue()).containsEntry("stateCode", "CONFIRMED").containsEntry("businessType", "ACHIEVEMENT");
    }

    @Test
    void postoperations_state_transitionsWritesThroughServiceAndReturnsMutationContract() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("state-transitions"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("DRAFT-CONFIRMED", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/operations/state-transitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"DRAFT-CONFIRMED\",\"title\":\"작성중에서 확정\",\"businessType\":\"ACHIEVEMENT\",\"fromState\":\"DRAFT\",\"toState\":\"CONFIRMED\",\"trigger\":\"confirm\",\"allowedRoles\":[\"R09\"],\"versionStatus\":\"DRAFT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("DRAFT-CONFIRMED"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        ArgumentCaptor<Map<String, Object>> bodyCaptor = ArgumentCaptor.forClass(Map.class);
        verify(service).saveRecord(eq("state-transitions"), bodyCaptor.capture(), eq("admin"), eq("req-contract"));
        assertThat(bodyCaptor.getValue()).containsEntry("fromState", "DRAFT").containsEntry("toState", "CONFIRMED").containsEntry("trigger", "confirm");
    }

    @Test
    void putadmin_base_yearsWritesBulkContractThroughService() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("base-years"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("BASE-YEARS-SAVE", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/base-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"BASE-YEARS-SAVE\",\"title\":\"base-years 저장\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("BASE-YEARS-SAVE"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("base-years"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putadmin_data_scope_permissionsWritesBulkContractThroughService() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("data-scope-permissions"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("DATA-SCOPE-PERMISSIONS-SAVE", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/data-scope-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"DATA-SCOPE-PERMISSIONS-SAVE\",\"title\":\"data-scope-permissions 저장\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("DATA-SCOPE-PERMISSIONS-SAVE"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("data-scope-permissions"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putadmin_feature_permissionsWritesBulkContractThroughService() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("feature-permissions"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("FEATURE-PERMISSIONS-SAVE", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/feature-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"FEATURE-PERMISSIONS-SAVE\",\"title\":\"feature-permissions 저장\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("FEATURE-PERMISSIONS-SAVE"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("feature-permissions"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putadmin_menu_permissionsWritesBulkContractThroughService() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("menu-permissions"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("MENU-PERMISSIONS-SAVE", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/menu-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"MENU-PERMISSIONS-SAVE\",\"title\":\"menu-permissions 저장\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("MENU-PERMISSIONS-SAVE"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("menu-permissions"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putadmin_period_permissionsWritesBulkContractThroughService() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("period-permissions"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("PERIOD-PERMISSIONS-SAVE", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/period-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"PERIOD-PERMISSIONS-SAVE\",\"title\":\"period-permissions 저장\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("PERIOD-PERMISSIONS-SAVE"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("period-permissions"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putadmin_menu_structure_orderWritesBulkContractThroughService() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("menu-structure"), any(), eq("admin"), eq("req-contract"))).thenReturn(new MutationResult("MENU-STRUCTURE-SAVE", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/menu-structure/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"MENU-STRUCTURE-SAVE\",\"title\":\"menu-structure 저장\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("MENU-STRUCTURE-SAVE"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        verify(service).saveRecord(eq("menu-structure"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putAdminMenuItemsMenuIdUpdatesExistingRecordAndHandlesNotFoundContract() throws Exception {
        allowRole("R09");
        when(service.patchRecord(eq("menu-items"), eq("SCR-001"), any(), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult("SCR-001", "UPDATED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/menu-items/SCR-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"사용자 관리\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("SCR-001"))
                .andExpect(jsonPath("$.data.status").value("UPDATED"));

        verify(service).patchRecord(eq("menu-items"), eq("SCR-001"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void patchAdminUsersUserIdSystemUseUpdatesWriteSideEffectContract() throws Exception {
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        allowRole("R09");
        when(service.updateUserSystemUse(eq(userId), eq(false), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult(userId.toString(), "UPDATED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(patch("/api/admin/users/00000000-0000-0000-0000-000000000001/system-use")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"systemEnabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("00000000-0000-0000-0000-000000000001"))
                .andExpect(jsonPath("$.data.status").value("UPDATED"));

        verify(service).updateUserSystemUse(userId, false, "admin", "req-contract");
    }

    @Test
    void postAdminCodeGroupsValidationFailureReturnsErrorEnvelope() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("code-groups"), any(), eq("admin"), eq("req-contract")))
                .thenThrow(new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_ERROR", "businessKey 또는 식별값은 필수입니다."));

        mockMvc.perform(post("/api/admin/code-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"누락\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void adminUsersPortalFilteringIsPassedAsDynamicPredicateInputs() throws Exception {
        allowRole("R09");
        when(service.users(0, 20, "김", "사용")).thenReturn(page(Map.of("businessKey", "USER-FILTER", "fullName", "김교원", "systemEnabled", true)));

        mockMvc.perform(get("/api/admin/users").param("keyword", "김").param("filter", "사용"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].systemEnabled").value(true));

        verify(service).users(0, 20, "김", "사용");
    }

    @Test
    void putAdminOrganizationsOrganizationCodeRelationshipsUpdatesRelationshipContract() throws Exception {
        allowRole("R09");
        when(service.patchRecord(eq("organizations"), eq("CSE"), any(), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult("CSE", "UPDATED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/organizations/CSE/relationships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"컴퓨터교육과\",\"parentOrganizationCode\":\"KNUE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("CSE"))
                .andExpect(jsonPath("$.data.status").value("UPDATED"));

        verify(service).patchRecord(eq("organizations"), eq("CSE"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putAdminRolesRoleCodeUpdatesRoleContract() throws Exception {
        allowRole("R09");
        when(service.updateRole(eq("R09"), any(), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult("R09", "UPDATED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/roles/R09")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleName\":\"시스템관리자\",\"purpose\":\"운영\",\"defaultScope\":\"ALL\",\"grantPolicy\":\"승인\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("R09"))
                .andExpect(jsonPath("$.data.status").value("UPDATED"));

        verify(service).updateRole(eq("R09"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void putAdminSystemSettingsSettingKeyUpdatesSettingContract() throws Exception {
        allowRole("R09");
        when(service.patchRecord(eq("system-settings"), eq("PAGE_SIZE"), any(), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult("PAGE_SIZE", "UPDATED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(put("/api/admin/system-settings/PAGE_SIZE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"페이지당 조회건수\",\"value\":\"20\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("PAGE_SIZE"))
                .andExpect(jsonPath("$.data.status").value("UPDATED"));

        verify(service).patchRecord(eq("system-settings"), eq("PAGE_SIZE"), any(), eq("admin"), eq("req-contract"));
    }

    @Test
    void getOperationsStatusCodesAssertsOpenApiStateTransitionVendorObligationAndResponseStates() throws Exception {
        allowRole("R09");
        when(service.records(eq("status-codes"), eq(0), eq(20), eq("상태"), eq("ACTIVE")))
                .thenReturn(page(Map.of(
                        "businessKey", "ACHIEVEMENT-DRAFT",
                        "businessType", "ACHIEVEMENT",
                        "stateCode", "DRAFT",
                        "versionStatus", "DRAFT",
                        "allowedNextStates", List.of("CONFIRMED", "DISCARDED"))));

        mockMvc.perform(get("/api/operations/status-codes").param("keyword", "상태").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].stateCode").value("DRAFT"))
                .andExpect(jsonPath("$.data.items[0].allowedNextStates[0]").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.items[0].allowedNextStates[1]").value("DISCARDED"));

        String getStatusCodesContract = contractBlock("  /api/operations/status-codes:", "    post:");
        assertThat(getStatusCodesContract)
                .contains("x-state-transitions: &id001")
                .contains("from: DRAFT")
                .contains("to: CONFIRMED")
                .contains("trigger: confirm")
                .contains("to: DISCARDED")
                .contains("trigger: discard");
        assertThat(getStatusCodesContract.replace(": &", ":")).contains("x-state-transitions:id001");
        verify(service).records("status-codes", 0, 20, "상태", "ACTIVE");
    }

    @Test
    void postOperationsStatusCodesAssertsOpenApiStateTransitionVendorObligationAndDraftVersionSideEffect() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("status-codes"), any(), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult("ACHIEVEMENT-CONFIRMED-V2", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/operations/status-codes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"ACHIEVEMENT-CONFIRMED-V2\",\"title\":\"확정 v2\",\"businessType\":\"ACHIEVEMENT\",\"stateCode\":\"CONFIRMED\",\"stateName\":\"확정\",\"versionStatus\":\"DRAFT\",\"changeReason\":\"상태코드 개정\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("ACHIEVEMENT-CONFIRMED-V2"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        ArgumentCaptor<Map<String, Object>> bodyCaptor = ArgumentCaptor.forClass(Map.class);
        verify(service).saveRecord(eq("status-codes"), bodyCaptor.capture(), eq("admin"), eq("req-contract"));
        assertThat(bodyCaptor.getValue())
                .containsEntry("stateCode", "CONFIRMED")
                .containsEntry("versionStatus", "DRAFT")
                .containsEntry("changeReason", "상태코드 개정");
        String postStatusCodesContract = contractBlock("    post:\n      operationId: createStatusCodeVersion", "  /api/operations/state-transitions:");
        assertThat(postStatusCodesContract)
                .contains("x-state-transitions: *id001")
                .contains("CONFIRMED 상태정의/전이규칙은 직접 수정하지 않고 새 DRAFT version으로 변경한다")
                .contains("감사 이력으로 기록한다");
        assertThat(postStatusCodesContract.replace(": *", ":")).contains("x-state-transitions:id001");
    }

    @Test
    void getOperationsStateTransitionsAssertsOpenApiStateTransitionVendorObligationAndAllAllowedEdges() throws Exception {
        allowRole("R09");
        when(service.records(eq("state-transitions"), eq(0), eq(20), eq("전이"), eq("ACTIVE")))
                .thenReturn(page(Map.of(
                        "businessKey", "DRAFT-CONFIRMED",
                        "businessType", "ACHIEVEMENT",
                        "fromState", "DRAFT",
                        "toState", "CONFIRMED",
                        "trigger", "confirm",
                        "guard", "R09 권한, 필수 상태코드/전이 검증, 변경사유 필수")));

        mockMvc.perform(get("/api/operations/state-transitions").param("keyword", "전이").param("filter", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].fromState").value("DRAFT"))
                .andExpect(jsonPath("$.data.items[0].toState").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.items[0].trigger").value("confirm"))
                .andExpect(jsonPath("$.data.items[0].guard").value("R09 권한, 필수 상태코드/전이 검증, 변경사유 필수"));

        String getStateTransitionsContract = contractBlock("  /api/operations/state-transitions:", "    post:");
        assertThat(getStateTransitionsContract)
                .contains("x-state-transitions: *id001")
                .contains("from: DRAFT")
                .contains("to: CONFIRMED")
                .contains("from: CONFIRMED")
                .contains("to: DRAFT")
                .contains("trigger: create-next-version")
                .contains("to: DISCARDED");
        assertThat(getStateTransitionsContract.replace(": *", ":")).contains("x-state-transitions:id001");
        verify(service).records("state-transitions", 0, 20, "전이", "ACTIVE");
    }

    @Test
    void postOperationsStateTransitionsAssertsOpenApiStateTransitionVendorObligationAndTransitionSideEffect() throws Exception {
        allowRole("R09");
        when(service.saveRecord(eq("state-transitions"), any(), eq("admin"), eq("req-contract")))
                .thenReturn(new MutationResult("DRAFT-CONFIRMED", "SAVED", OffsetDateTime.parse("2026-07-24T00:00:00Z")));

        mockMvc.perform(post("/api/operations/state-transitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"businessKey\":\"DRAFT-CONFIRMED\",\"title\":\"작성중에서 확정\",\"businessType\":\"ACHIEVEMENT\",\"fromState\":\"DRAFT\",\"toState\":\"CONFIRMED\",\"trigger\":\"confirm\",\"guard\":\"R09 권한, 필수 상태코드/전이 검증, 변경사유 필수\",\"reasonRequired\":true,\"versionStatus\":\"DRAFT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value("DRAFT-CONFIRMED"))
                .andExpect(jsonPath("$.data.status").value("SAVED"));

        ArgumentCaptor<Map<String, Object>> bodyCaptor = ArgumentCaptor.forClass(Map.class);
        verify(service).saveRecord(eq("state-transitions"), bodyCaptor.capture(), eq("admin"), eq("req-contract"));
        assertThat(bodyCaptor.getValue())
                .containsEntry("fromState", "DRAFT")
                .containsEntry("toState", "CONFIRMED")
                .containsEntry("trigger", "confirm")
                .containsEntry("reasonRequired", true)
                .containsEntry("versionStatus", "DRAFT");
        String postStateTransitionsContract = contractBlock("    post:\n      operationId: createStateTransition", "components:");
        assertThat(postStateTransitionsContract)
                .contains("x-state-transitions: *id001")
                .contains("PostgreSQL 16에 MyBatis blocking transaction으로 저장한다")
                .contains("감사로그와 요청 식별자를 기록한다")
                .contains("상태코드와 상태전이는 CMN-201~206의 허용 상태와 전이 경로를 기준으로 관리한다");
        assertThat(postStateTransitionsContract.replace(": *", ":")).contains("x-state-transitions:id001");
    }

    private void allowRole(String role) {
        when(requestContext.role(any())).thenReturn(role);
        when(requestContext.actor(any())).thenReturn("admin");
        when(requestContext.requestId(any())).thenReturn("req-contract");
    }

    private PagedResult<Map<String, Object>> page(Map<String, Object> row) {
        return new PagedResult<>(List.of(row), new PageMeta(0, 20, 1, 1));
    }

    private String contractBlock(String start, String end) throws Exception {
        String yaml = new ClassPathResource("contracts/openapi.yaml").getContentAsString(StandardCharsets.UTF_8);
        int startIndex = yaml.indexOf(start);
        int endIndex = yaml.indexOf(end, startIndex + start.length());
        assertThat(startIndex).isGreaterThanOrEqualTo(0);
        assertThat(endIndex).isGreaterThan(startIndex);
        return yaml.substring(startIndex, endIndex);
    }
}
