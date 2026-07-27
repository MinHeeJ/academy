package kr.ac.knue.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class SessionFilter extends OncePerRequestFilter {
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.equals("/api/health") || path.equals("/api/auth/login") || path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        boolean hasSession = hasCookieSession(request) || hasBearerSession(request);
        boolean adminPath = request.getRequestURI().startsWith("/api/admin") || request.getRequestURI().startsWith("/api/security") || request.getRequestURI().startsWith("/api/operations");
        String role = request.getHeader("X-Role-Code");
        if (!hasSession) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "인증이 필요합니다");
            return;
        }
        if (adminPath && role != null && !role.isBlank() && !"R09".equals(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "권한이 없습니다");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean hasCookieSession(HttpServletRequest request) {
        return request.getCookies() != null && Arrays.stream(request.getCookies())
            .anyMatch(cookie -> "ACADEMY_SESSION".equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank());
    }

    private boolean hasBearerSession(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return false;
        }
        return !authorization.substring("Bearer ".length()).isBlank();
    }
}
