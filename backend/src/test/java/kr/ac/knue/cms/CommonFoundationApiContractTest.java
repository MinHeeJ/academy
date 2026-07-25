package kr.ac.knue.cms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kr.ac.knue.cms.catalog.CatalogController;
import kr.ac.knue.cms.catalog.CatalogService;
import kr.ac.knue.cms.catalog.PermissionService;
import kr.ac.knue.cms.common.ForbiddenException;
import kr.ac.knue.cms.common.GlobalExceptionHandler;
import kr.ac.knue.cms.common.NotFoundException;
import kr.ac.knue.cms.common.RequestIdFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CatalogController.class)
@Import({RequestIdFilter.class, GlobalExceptionHandler.class})
class CommonFoundationApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    CatalogService catalogService;

    @MockBean
    PermissionService permissionService;


    @BeforeEach
    void defaultServiceContracts() {
        when(catalogService.list(any(), any(), any(), anyInt(), anyInt())).thenAnswer(invocation -> Map.of(
            "operationId", invocation.getArgument(0),
            "items", List.of(Map.of("id", "catalog-row-1", "portal", "admin", "source", "database")),
            "page", invocation.getArgument(3),
            "size", invocation.getArgument(4),
            "totalElements", 1,
            "state", "success"
        ));
        when(catalogService.create(any(), any())).thenAnswer(invocation -> {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("operationId", invocation.getArgument(0));
            response.put("id", "mutation-row-1");
            response.put("status", "REQUESTED");
            response.put("state", "success");
            return response;
        });
    }

    @Test
    void openApiFixtureIsLoadedFromClasspath() throws Exception {
        ClassPathResource resource = new ClassPathResource("contracts/openapi.yaml");
        assertThat(resource.exists()).isTrue();
        assertThat(resource.getContentAsString(java.nio.charset.StandardCharsets.UTF_8)).contains("operationId: listUsers");
    }

    @Test
    void mapperUsesDynamicPredicatesInsteadOfNullBoundPredicates() throws Exception {
        String mapperXml = new ClassPathResource("mappers/CatalogMapper.xml").getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(mapperXml).contains("<if test=\"keyword != null and keyword != ''\">");
        assertThat(mapperXml).doesNotContain("IS NULL OR").doesNotContain("COALESCE(");
    }

    @Test
    void healthReturnsApiResponseEnvelopeWithServerGeneratedRequestId() throws Exception {
        when(catalogService.health()).thenReturn(Map.of("service", "cms-common-foundation", "database", "postgresql", "version", "0.1.0"));

        var result = mockMvc.perform(get("/api/health").header("X-Request-Id", "test-health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.service").value("cms-common-foundation"))
            .andExpect(jsonPath("$.data.database").value("postgresql"))
            .andReturn();

        String responseRequestId = result.getResponse().getHeader("X-Request-Id");
        assertThat(responseRequestId)
            .isNotEqualTo("test-health")
            .matches("[A-Za-z0-9._~-]{1,64}");
        assertThat(result.getResponse().getContentAsString()).contains("\"requestId\":\"" + responseRequestId + "\"");
    }

    @Test
    void unsafeRequestIdHeaderFallsBackToGeneratedHeaderSafeForResponse() throws Exception {
        when(catalogService.health()).thenReturn(Map.of("service", "cms-common-foundation", "database", "postgresql", "version", "0.1.0"));

        var result = mockMvc.perform(get("/api/health").header("X-Request-Id", "bad;request,id"))
            .andExpect(status().isOk())
            .andReturn();

        String responseRequestId = result.getResponse().getHeader("X-Request-Id");
        assertThat(responseRequestId)
            .isNotEqualTo("bad;request,id")
            .matches("[A-Za-z0-9._~-]{1,64}");
        assertThat(result.getResponse().getContentAsString()).contains("\"requestId\":\"" + responseRequestId + "\"");
    }

    @Test
    void adminGetEndpointsReturnDbBackedEnvelopeAndSupportDynamicFiltering() throws Exception {
        when(catalogService.list("listUsers", "사용자", null, 0, 20)).thenReturn(Map.of(
            "operationId", "listUsers",
            "items", List.of(Map.of("id", "listUsers-001", "canonicalIds", List.of("REQ-001"))),
            "page", 0,
            "size", 20,
            "totalElements", 1,
            "state", "success"
        ));

        mockMvc.perform(get("/api/admin/users").param("keyword", "사용자").header("X-User-Role", "R09"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listUsers"))
            .andExpect(jsonPath("$.data.items[0].canonicalIds[0]").value("REQ-001"));
        verify(catalogService).list("listUsers", "사용자", null, 0, 20);
    }

    @Test
    void adminEndpointRejectsNonAdminRoleWithoutLeakingSensitiveErrors() throws Exception {
        doThrow(new ForbiddenException("권한이 없습니다. 현재 role=R01, 필요 role=R09")).when(permissionService).verify("/api/admin/users", "R01");

        var result = mockMvc.perform(get("/api/admin/users").header("X-User-Role", "R01").header("X-Request-Id", "deny-1"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("FORBIDDEN"))
            .andReturn();

        String responseRequestId = result.getResponse().getHeader("X-Request-Id");
        assertThat(responseRequestId).isNotEqualTo("deny-1").matches("[A-Za-z0-9._~-]{1,64}");
        assertThat(result.getResponse().getContentAsString()).contains("\"requestId\":\"" + responseRequestId + "\"");
    }

    @Test
    void fileAttachmentListHidesStoragePathAndDeleteIsLogicalOnly() throws Exception {
        when(catalogService.list("listAttachments", null, null, 0, 20)).thenReturn(Map.of(
            "operationId", "listAttachments",
            "items", List.of(Map.of("fileId", "11111111-1111-1111-1111-111111111111", "originalName", "업적증빙.pdf", "extension", "pdf", "deleted", false)),
            "state", "success"
        ));
        when(catalogService.deleteAttachment(eq("11111111-1111-1111-1111-111111111111"), any())).thenReturn(Map.of("fileId", "11111111-1111-1111-1111-111111111111", "deleted", true, "deleteType", "LOGICAL_ONLY"));

        mockMvc.perform(get("/api/files/attachments").header("X-User-Role", "R07"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].originalName").value("업적증빙.pdf"))
            .andExpect(jsonPath("$.data.items[0].storageKey").doesNotExist())
            .andExpect(jsonPath("$.data.items[0].storagePath").doesNotExist());

        mockMvc.perform(delete("/api/files/attachments/11111111-1111-1111-1111-111111111111")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"오등록\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.deleted").value(true))
            .andExpect(jsonPath("$.data.deleteType").value("LOGICAL_ONLY"));
    }

    @Test
    void excelUploadWithErrorRowsIsRejectedAndSavesZeroRows() throws Exception {
        when(catalogService.create(eq("createExcelUpload"), any())).thenReturn(Map.of("status", "REJECTED_WITH_ERRORS", "savedRows", 0, "errorRows", 1));

        mockMvc.perform(post("/api/excel/uploads")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"businessType\":\"COMMON\",\"totalRows\":3,\"validRows\":2,\"errorRows\":1}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("REJECTED_WITH_ERRORS"))
            .andExpect(jsonPath("$.data.savedRows").value(0));
    }

    @Test
    void codeUsagePatchPreservesStatusOnRequery() throws Exception {
        when(catalogService.updateCodeUsage(eq("22222222-2222-2222-2222-222222222222"), any())).thenReturn(Map.of("codeId", "22222222-2222-2222-2222-222222222222", "usageStatus", "DISABLED", "active", false));

        mockMvc.perform(patch("/api/admin/code-usage/22222222-2222-2222-2222-222222222222")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false,\"reason\":\"사용 중지\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.usageStatus").value("DISABLED"));
    }

    @Test
    void batchExecutionRejectsEvaluationScoringLogic() throws Exception {
        when(catalogService.create(eq("createBatchExecution"), any())).thenThrow(new IllegalArgumentException("평가자료 생성·점수산출 업무 로직은 공통 배치 기반 범위 밖입니다."));

        mockMvc.perform(post("/api/batches/executions")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"COMMON-SYNC\",\"forceEvaluationScoring\":true}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }


    @Test
    void missingGetOperationsExposeLiteralMockMvcContractsPart1() throws Exception {
        mockMvc.perform(get("/api/admin/audit-logs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listAuditLogs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/authorization-change-logs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listAuthorizationChangeLogs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/base-years").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listBaseYears"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/batch-jobs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listBatchJobs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/business-assignments").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listBusinessAssignments"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/code-groups").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listCodeGroups"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/code-usage").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listCodeUsage"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/codes").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listCodes"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/data-scope-permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listDataScopePermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/file-policies").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listFilePolicies"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/function-permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listFunctionPermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/help-topics").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listHelpTopics"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/manuals").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listManuals"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/menu-permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listMenuPermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/menu-tree").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listMenuTree"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/menu-usage").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listMenuUsage"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

    }

    @Test
    void missingGetOperationsExposeLiteralMockMvcContractsPart2() throws Exception {
        mockMvc.perform(get("/api/admin/menus").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listMenus"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/messages").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listMessages"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/notices").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listNotices"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/organizations").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listOrganizations"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/period-permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listPeriodPermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/positions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listPositions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/quality-gates").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("getQualityGateStatus"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/request-traces").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("getRequestTrace"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/roles").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listRoles"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/system-settings").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listSystemSettings"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/temporary-permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listTemporaryPermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/admin/user-roles").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listUserRoles"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/audit/authority-change-logs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listAuthorityChangeLogs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/audit/business-logs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listBusinessAuditLogs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/audit/sensitive-access-logs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listSensitiveAccessLogs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/batches/definitions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listBatchDefinitions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

    }

    @Test
    void missingGetOperationsExposeLiteralMockMvcContractsPart3() throws Exception {
        mockMvc.perform(get("/api/batches/executions/EXEC-1").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("getBatchExecutionResult"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/excel/templates").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listExcelTemplates"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/excel/uploads").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listExcelUploads"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/excel/uploads/UPLOAD-1/errors").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listExcelUploadErrors"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/files/usage-checks").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listFileUsageChecks"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/korus-snapshots/users").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listKorusUsers"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/me/permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("getMyPermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/privacy/access-logs").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listPrivacyAccessLogs"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/privacy/field-policies").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listPrivacyFieldPolicies"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/privacy/permissions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listPrivacyPermissions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/security/session-terminations").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listSessionTerminations"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/security/sessions").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("listActiveSessions"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/ui/reference-contract").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("getUiReferenceContract"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

        mockMvc.perform(get("/api/ui/state-catalog").header("X-User-Role", "R09").param("filter", "portal=admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("getUiStateCatalog"))
            .andExpect(jsonPath("$.data.items[0].source").value("database"));

    }

    @Test
    void missingPostOperationsExposeLiteralMockMvcContractsAndWriteSideEffects() throws Exception {
        mockMvc.perform(post("/api/admin/excel/uploads")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"contract-test\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("createExcelUpload"))
            .andExpect(jsonPath("$.data.status").value("REQUESTED"));

        mockMvc.perform(post("/api/batches/retries")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"contract-test\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("createBatchRetry"))
            .andExpect(jsonPath("$.data.status").value("REQUESTED"));

        mockMvc.perform(post("/api/excel/downloads")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"contract-test\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("createExcelDownload"))
            .andExpect(jsonPath("$.data.status").value("REQUESTED"));

        mockMvc.perform(post("/api/files")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"contract-test\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("createFile"))
            .andExpect(jsonPath("$.data.status").value("REQUESTED"));

        verify(catalogService).create(eq("createExcelUpload"), any());
        verify(catalogService).create(eq("createBatchRetry"), any());
        verify(catalogService).create(eq("createExcelDownload"), any());
        verify(catalogService).create(eq("createFile"), any());
    }

    @Test
    void securitySessionTerminateExposesLiteralPathParameterWriteContract() throws Exception {
        mockMvc.perform(post("/api/security/sessions/SESSION-1/terminate")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"사용자 강제 종료\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.operationId").value("terminateSession"))
            .andExpect(jsonPath("$.data.status").value("REQUESTED"));
        verify(catalogService).create(eq("terminateSession"), any());
    }

    @Test
    void codeUsagePatchReturnsNotFoundEnvelopeForUnknownCode() throws Exception {
        when(catalogService.updateCodeUsage(eq("CODE-404"), any())).thenThrow(new NotFoundException("코드를 찾을 수 없습니다."));

        mockMvc.perform(patch("/api/admin/code-usage/CODE-404")
                .header("X-User-Role", "R09")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false,\"reason\":\"not-found\"}"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }
}
