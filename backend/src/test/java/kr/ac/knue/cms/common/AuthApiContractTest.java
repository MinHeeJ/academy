package kr.ac.knue.cms.common;

import kr.ac.knue.cms.common.api.BusinessException;
import kr.ac.knue.cms.common.auth.AuthController;
import kr.ac.knue.cms.common.auth.AuthenticatedSession;
import kr.ac.knue.cms.common.auth.AuthenticationService;
import kr.ac.knue.cms.common.config.RequestContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    AuthenticationService authenticationService;

    @MockBean
    RequestContext requestContext;

    @Test
    void postApiAuthLoginUsesAuthenticationServiceAndReturnsSessionCookieContract() throws Exception {
        UUID sessionId = UUID.fromString("00000000-0000-0000-0000-000000000099");
        when(requestContext.requestId(any())).thenReturn("req-login");
        when(authenticationService.login("admin", "secret"))
                .thenReturn(new AuthenticatedSession(sessionId, OffsetDateTime.now().plusHours(2), Map.of(
                        "loginId", "admin",
                        "fullName", "시스템관리자",
                        "roles", "R09"
                )));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginId\":\"admin\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("CMSSESSION=00000000-0000-0000-0000-000000000099")))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.requestId").value("req-login"))
                .andExpect(jsonPath("$.data.loginId").value("admin"))
                .andExpect(jsonPath("$.data.roles").value("R09"));

        verify(authenticationService).login("admin", "secret");
    }

    @Test
    void postApiAuthLoginValidationFailureReturns422Contract() throws Exception {
        when(requestContext.requestId(any())).thenReturn("req-login-validation");
        when(authenticationService.login("", ""))
                .thenThrow(new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_ERROR", "아이디와 비밀번호를 입력해 주세요."));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginId\":\"\",\"password\":\"\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }
}
