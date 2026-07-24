package kr.ac.knue.cms.common.web;

import jakarta.servlet.http.HttpServletRequest;
import kr.ac.knue.cms.common.api.ApiResponse;
import kr.ac.knue.cms.common.config.RequestContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {
    private final HealthService healthService;
    private final RequestContext requestContext;

    public HealthController(HealthService healthService, RequestContext requestContext) {
        this.healthService = healthService;
        this.requestContext = requestContext;
    }

    @GetMapping("/api/health")
    public ApiResponse<Map<String, Object>> health(HttpServletRequest request) {
        return ApiResponse.ok(healthService.health(), requestContext.requestId(request));
    }
}
