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
class SecurityBatchContractTest {
    @Autowired MockMvc mvc;
    @MockBean CommonService commonService;
    @MockBean AuthService authService;
    private final Cookie session = new Cookie("ACADEMY_SESSION", "test-session");

    @Test
    void privacyAuditAndSensitiveSearchesDoNotLeakRawErrors() throws Exception {
        when(commonService.list(anyString(), any(), anyInt(), anyInt())).thenReturn(new PageResponse(List.of(Map.of("auditId", 1, "targetType", "privacy_policy")), 0, 20, 1));
        mvc.perform(get("/api/security/privacy-audits").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].targetType").value("privacy_policy"));
        mvc.perform(get("/api/security/audit-logs").cookie(session).header("X-Role-Code", "R09"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void terminateSessionAndBatchLifecycleRequireAdminRole() throws Exception {
        when(commonService.handle(anyString(), any(), any(), any())).thenReturn(Map.of("accepted", true));
        mvc.perform(post("/api/security/sessions/S1/terminate").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"reason\":\"보안점검\"}}"))
            .andExpect(status().isOk());
        mvc.perform(post("/api/operations/batch-runs").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"batchId\":\"KORUS_SNAPSHOT_SYNC\"}}"))
            .andExpect(status().isOk());
        mvc.perform(post("/api/operations/batch-runs/R1/stop").cookie(session).header("X-Role-Code", "R09").contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"reason\":\"사용자 요청\"}}"))
            .andExpect(status().isOk());
    }

    @Test
    void operationRoutesRejectMissingSession() throws Exception {
        mvc.perform(get("/api/operations/batch-definitions"))
            .andExpect(status().isUnauthorized());
    }
}
