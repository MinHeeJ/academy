package kr.ac.knue.common;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import kr.ac.knue.common.api.CommandRequest;
import kr.ac.knue.common.api.CommonController;
import kr.ac.knue.common.api.PageResponse;
import kr.ac.knue.common.service.AuthService;
import kr.ac.knue.common.service.CommonService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CommonController.class)
class MissingOperationContractTest {
    private static final String COMMAND_JSON = "{\"values\":{\"userId\":\"admin\",\"orgCode\":\"KNUE\",\"appointmentCode\":\"PROF\",\"effectiveFrom\":\"2026-03-01\",\"roleCode\":\"R09\",\"approvedBy\":\"admin\",\"validFrom\":\"2026-03-01\",\"groupId\":\"ACADEMY_STATUS\",\"groupName\":\"학사상태\",\"ownerDepartment\":\"ACADEMIC\",\"templateCode\":\"USR\",\"templateName\":\"사용자 업로드\",\"requiredColumns\":\"userId,userName\",\"batchId\":\"KORUS_SNAPSHOT_SYNC\",\"settingValue\":\"Y\",\"maxSizeMb\":\"20\",\"maxFileCount\":\"5\",\"allowedExtensions\":\"pdf,xlsx\",\"menuName\":\"시스템관리\",\"privacyGrade\":\"HIGH\",\"maskingRule\":\"NAME\",\"batchName\":\"KORUS 동기화\",\"dataScope\":\"ALL\",\"codeName\":\"재학\"},\"reason\":\"계약 테스트\"}";

    @Autowired MockMvc mvc;
    @MockBean CommonService commonService;
    @MockBean AuthService authService;

    private final Cookie session = new Cookie("ACADEMY_SESSION", "contract-session");

    @BeforeEach
    void setUp() {
        when(commonService.list(anyString(), any(), anyInt(), anyInt()))
            .thenReturn(new PageResponse(List.of(Map.of("id", "ROW-1", "name", "계약 데이터", "status", "ACTIVE")), 0, 20, 1));
        when(commonService.handle(anyString(), any(), any(CommandRequest.class), anyString()))
            .thenReturn(Map.of("accepted", true, "id", "ROW-1", "action", "contract"));
        when(authService.login(eq("admin"), eq("password")))
            .thenReturn(Map.of("sessionId", "SESSION-1", "userId", "admin", "roleCode", "R09"));
    }

    @Test
    void openApiFixtureIsLoadedFromClasspathForContractInventory() throws Exception {
        String openapi = new String(new ClassPathResource("contracts/openapi.yaml").getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Assertions.assertThat(openapi)
            .contains("/admin/appointments:")
            .contains("/operations/batch-runs/{runId}/retry:")
            .contains("/auth/login:");
    }

    @Test
    void adminListOperationsExposePersistedPageAndPortalKeywordFiltering() throws Exception {
        mvc.perform(get("/api/admin/appointments").param("keyword", "학과").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1)).andExpect(jsonPath("$.data.items[0].status").value("ACTIVE"));
        mvc.perform(get("/api/admin/base-years").param("keyword", "2026").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].name").value("계약 데이터"));
        mvc.perform(get("/api/admin/code-groups").param("keyword", "상태").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.page").value(0));
        mvc.perform(get("/api/admin/code-groups/ACADEMY_STATUS/codes").param("keyword", "재학").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.size").value(20));
        mvc.perform(get("/api/admin/file-policies").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/api/admin/menus").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(get("/api/admin/organizations").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].id").value("ROW-1"));
        mvc.perform(get("/api/admin/permissions").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(get("/api/admin/settings").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].status").value("ACTIVE"));
        mvc.perform(get("/api/admin/user-roles").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].name").value("계약 데이터"));

        verify(commonService).list(eq("appointments"), eq("학과"), eq(0), eq(20));
        verify(commonService).list(eq("base-years"), eq("2026"), eq(0), eq(20));
        verify(commonService).list(eq("code-details"), eq("재학"), eq(0), eq(20));
    }

    @Test
    void adminWriteOperationsReturnCommandEnvelopeAndCallServiceSideEffects() throws Exception {
        mvc.perform(post("/api/admin/appointments").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(post("/api/admin/code-groups").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value("ROW-1"));
        mvc.perform(post("/api/admin/user-roles").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(delete("/api/admin/user-roles/ASSIGN-1").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));

        verify(commonService).handle(eq("saveAppointment"), isNull(), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("createCodeGroup"), isNull(), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("assignUserRole"), isNull(), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("revokeUserRole"), eq("ASSIGN-1"), any(CommandRequest.class), anyString());
    }

    @Test
    void authOperationsSetAndClearSessionCookieWithBodyContract() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"userId\":\"admin\",\"password\":\"password\"}"))
            .andExpect(status().isOk())
            .andExpect(cookie().value("ACADEMY_SESSION", "SESSION-1"))
            .andExpect(jsonPath("$.data.userId").value("admin"))
            .andExpect(jsonPath("$.data.roleCode").value("R09"));
        mvc.perform(post("/api/auth/logout").cookie(session))
            .andExpect(status().isOk())
            .andExpect(cookie().maxAge("ACADEMY_SESSION", 0))
            .andExpect(jsonPath("$.data.status").value("TERMINATED"));
    }

    @Test
    void excelSecurityAndOperationsListRoutesReturnPageContracts() throws Exception {
        mvc.perform(get("/api/excel/templates").cookie(session))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(get("/api/security/privacy-policies").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].status").value("ACTIVE"));
        mvc.perform(get("/api/security/session-history").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].id").value("ROW-1"));
        mvc.perform(get("/api/security/sessions").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/api/operations/batch-runs").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(get("/api/operations/batch-runs/RUN-1/results").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.size").value(1));

        verify(commonService).list(eq("templates"), isNull(), eq(0), eq(20));
        verify(commonService).list(eq("batch-runs"), eq("RUN-1"), eq(0), eq(1));
    }

    @Test
    void excelIntegrationAndOperationsCommandsValidateWriteSideEffects() throws Exception {
        mvc.perform(post("/api/excel/templates").cookie(session).contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(post("/api/integration/korus/sync").cookie(session).contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value("ROW-1"));
        mvc.perform(post("/api/operations/batch-runs/RUN-1/retry").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));

        verify(commonService).handle(eq("createExcelTemplate"), isNull(), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("syncKorusSnapshots"), isNull(), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("retryBatchRun"), eq("RUN-1"), any(CommandRequest.class), anyString());
    }

    @Test
    void putOperationsUseLiteralPathValuesAndRejectInvalidRequestBodies() throws Exception {
        mvc.perform(put("/api/admin/base-years/2026").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(put("/api/admin/code-groups/ACADEMY_STATUS/codes/ENROLLED").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value("ROW-1"));
        mvc.perform(put("/api/admin/file-policies/COMMON").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(put("/api/admin/menus/MENU-1").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(put("/api/admin/settings/PORTAL_NOTICE_ENABLED").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value("ROW-1"));
        mvc.perform(put("/api/operations/batch-definitions/KORUS_SNAPSHOT_SYNC").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(put("/api/security/privacy-policies/RESIDENT_NO").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(COMMAND_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(put("/api/admin/settings/PORTAL_NOTICE_ENABLED").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content("{\"values\":{}}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));

        verify(commonService).handle(eq("updateBaseYear"), eq("2026"), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("updateCodeDetail"), eq("ENROLLED"), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("updateFilePolicy"), eq("COMMON"), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("updateMenu"), eq("MENU-1"), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("updateSetting"), eq("PORTAL_NOTICE_ENABLED"), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("updateBatchDefinition"), eq("KORUS_SNAPSHOT_SYNC"), any(CommandRequest.class), anyString());
        verify(commonService).handle(eq("updatePrivacyPolicy"), eq("RESIDENT_NO"), any(CommandRequest.class), anyString());
    }
}
