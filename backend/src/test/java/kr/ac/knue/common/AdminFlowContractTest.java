package kr.ac.knue.common;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import kr.ac.knue.common.api.PageResponse;
import kr.ac.knue.common.service.AuthService;
import kr.ac.knue.common.service.CommonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
class AdminFlowContractTest {
    @Autowired MockMvc mvc;
    @MockBean CommonService commonService;
    @MockBean AuthService authService;
    private final Cookie session = new Cookie("ACADEMY_SESSION", "test-session");

    @Test
    void searchUsersUsesCookieSessionAndReturnsPersistedPageContract() throws Exception {
        when(commonService.list(eq("users"), eq("kim"), eq(0), eq(20))).thenReturn(new PageResponse(List.of(Map.of("userId", "admin", "enabled", true)), 0, 20, 1));
        mvc.perform(get("/api/admin/users").param("keyword", "kim").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].userId").value("admin"))
            .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void searchUsersAcceptsBearerSessionForFrontendApiClientFallback() throws Exception {
        when(commonService.list(eq("users"), isNull(), eq(0), eq(20))).thenReturn(new PageResponse(List.of(Map.of("userId", "admin", "enabled", true)), 0, 20, 1));
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer test-session").header("X-Role-Code", "R09"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].userId").value("admin"))
            .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void updateUserAccountRejectsEmptyCommandBeforeServiceWrite() throws Exception {
        mvc.perform(patch("/api/admin/users/admin").cookie(session).header("X-Role-Code", "R09")
            .contentType(MediaType.APPLICATION_JSON).content("{\"values\":{}}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
        verify(commonService, never()).handle(eq("updateUserAccount"), any(), any(), any());
    }

    @Test
    void nonAdminRoleCannotCallAdminSearchDirectly() throws Exception {
        mvc.perform(get("/api/admin/roles").cookie(session).header("X-Role-Code", "R01"))
            .andExpect(status().isForbidden());
    }

    @Test
    void organizationRolePermissionWriteFlowsReturnActionEnvelope() throws Exception {
        when(commonService.handle(anyString(), any(), any(), any())).thenReturn(Map.of("accepted", true));
        String body = "{\"values\":{\"orgName\":\"교육학과\",\"effectiveFrom\":\"2026-01-01\",\"dataScope\":\"ALL\",\"roleCode\":\"R09\",\"menuId\":\"M001\"},\"reason\":\"계약 테스트\"}";
        mvc.perform(put("/api/admin/organizations/EDU").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(put("/api/admin/roles/R09").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(put("/api/admin/permissions").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
    }
}
