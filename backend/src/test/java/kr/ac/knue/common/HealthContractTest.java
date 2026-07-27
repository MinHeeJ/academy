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
import kr.ac.knue.common.config.RequestIdFilter;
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
class HealthContractTest {
    @Autowired MockMvc mvc;
    @MockBean CommonService commonService;
    @MockBean AuthService authService;

    @Test
    void openApiFixtureContainsHealthOperation() throws Exception {
        String openapi = new String(new ClassPathResource("contracts/openapi.yaml").getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        org.assertj.core.api.Assertions.assertThat(openapi).contains("operationId: getHealth", "/health:");
    }

    @Test
    void getHealthReturnsApiResponseEnvelope() throws Exception {
        mvc.perform(get("/api/health").header("X-Request-Id", "req-health"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Request-Id", matchesPattern("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")))
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.status").value("UP"))
            .andExpect(jsonPath("$.requestId").value(matchesPattern("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")));
    }

    @Test
    void requestIdHeaderUsesAllowlistedValueOrSafeFallback() {
        org.assertj.core.api.Assertions.assertThat(RequestIdFilter.safeRequestId("REQ-2026_07.27:abc"))
            .matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

        String fallback = RequestIdFilter.safeRequestId("req-ok\r\nSet-Cookie: attacker=true");

        org.assertj.core.api.Assertions.assertThat(fallback)
            .doesNotContain("Set-Cookie")
            .doesNotContain("\r")
            .doesNotContain("\n")
            .matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }
}
