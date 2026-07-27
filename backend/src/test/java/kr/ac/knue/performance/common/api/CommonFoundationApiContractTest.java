package kr.ac.knue.performance.common.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CommonFoundationApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    void openapi_fixture_is_available_on_classpath() {
        assertThat(new ClassPathResource("contracts/openapi.yaml").exists()).isTrue();
    }

    @Test
    void health_returns_api_response_envelope() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.status").value("UP"));
    }

    @Test
    void admin_write_persists_to_app_user_and_requery_returns_value() throws Exception {
        mockMvc.perform(put("/api/admin/users")
                .contentType("application/json")
                .content("""
                    {"businessId":"USR-TDD-001","title":"홍길동 사용자","status":"ACTIVE","changeReason":"테스트 저장","payload":{"employeeNo":"TDD001"}}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.businessId").value("USR-TDD-001"));

        mockMvc.perform(get("/api/admin/users").param("q", "USR-TDD-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("USR-TDD-001"));
    }

    @Test
    void unauthorized_role_receives_403_envelope() throws Exception {
        mockMvc.perform(put("/api/admin/users")
                .header("X-User-Role", "R01")
                .contentType("application/json")
                .content("""
                    {"businessId":"USR-DENIED","title":"권한 없음","changeReason":"권한 검증"}
                    """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void validation_error_does_not_leak_sensitive_stacktrace() throws Exception {
        mockMvc.perform(put("/api/admin/users")
                .contentType("application/json")
                .content("""
                    {"businessId":"","title":""}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("필수 입력값을 확인하세요."));
    }
}
