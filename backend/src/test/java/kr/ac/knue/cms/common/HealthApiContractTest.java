package kr.ac.knue.cms.common;

import kr.ac.knue.cms.common.config.RequestContext;
import kr.ac.knue.cms.common.web.HealthController;
import kr.ac.knue.cms.common.web.HealthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthController.class)
class HealthApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    HealthService healthService;

    @MockBean
    RequestContext requestContext;

    @Test
    void getApiHealthReturnsDatabaseAndMigrationContract() throws Exception {
        when(requestContext.requestId(any())).thenReturn("req-health");
        when(healthService.health()).thenReturn(Map.of(
                "status", "UP",
                "database", "UP",
                "flywayVersion", "1",
                "application", "cms-common"
        ));

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.requestId").value("req-health"))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.database").value("UP"))
                .andExpect(jsonPath("$.data.flywayVersion").value("1"))
                .andExpect(jsonPath("$.data.application").value("cms-common"));

        verify(healthService).health();
    }
}
