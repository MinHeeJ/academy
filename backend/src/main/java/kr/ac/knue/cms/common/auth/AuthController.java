package kr.ac.knue.cms.common.auth;

import jakarta.servlet.http.HttpServletRequest;
import kr.ac.knue.cms.common.api.ApiResponse;
import kr.ac.knue.cms.common.config.RequestContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
public class AuthController {
    private final AuthenticationService authenticationService;
    private final RequestContext requestContext;

    public AuthController(AuthenticationService authenticationService, RequestContext requestContext) {
        this.authenticationService = authenticationService;
        this.requestContext = requestContext;
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String loginId = String.valueOf(body.getOrDefault("loginId", ""));
        String password = String.valueOf(body.getOrDefault("password", ""));
        AuthenticatedSession authenticatedSession = authenticationService.login(loginId, password);
        ResponseCookie cookie = ResponseCookie.from("CMSSESSION", authenticatedSession.sessionId().toString())
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.between(java.time.OffsetDateTime.now(), authenticatedSession.expiresAt()).isNegative()
                        ? Duration.ZERO
                        : Duration.between(java.time.OffsetDateTime.now(), authenticatedSession.expiresAt()))
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok(authenticatedSession.principal(), requestContext.requestId(request)));
    }
}
