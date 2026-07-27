package kr.ac.knue.common.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestIdFilter extends OncePerRequestFilter {
    public static final String ATTRIBUTE = "requestId";
    private static final int MAX_REQUEST_ID_LENGTH = 80;
    private static final Pattern REQUEST_ID_ALLOWLIST = Pattern.compile("[A-Za-z0-9._:-]{1," + MAX_REQUEST_ID_LENGTH + "}");
    private static final ThreadLocal<String> CURRENT_REQUEST_ID = new ThreadLocal<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString();
        response.setHeader("X-Request-Id", requestId);
        CURRENT_REQUEST_ID.set(requestId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            CURRENT_REQUEST_ID.remove();
        }
    }

    public static String safeRequestId(String candidate) {
        return isAllowedRequestId(candidate) ? canonicalRequestId(candidate) : UUID.randomUUID().toString();
    }

    private static boolean isAllowedRequestId(String candidate) {
        return candidate != null && REQUEST_ID_ALLOWLIST.matcher(candidate).matches();
    }

    private static String canonicalRequestId(String candidate) {
        return UUID.nameUUIDFromBytes(candidate.getBytes(StandardCharsets.UTF_8)).toString();
    }

    public static String currentRequestId() {
        String requestId = CURRENT_REQUEST_ID.get();
        return requestId == null ? "unknown" : requestId;
    }
}
