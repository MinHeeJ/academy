package kr.ac.knue.cms.common;

import kr.ac.knue.cms.common.config.RequestContext;
import kr.ac.knue.cms.common.config.RequestIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class RequestIdFilterTest {
    private final RequestIdFilter filter = new RequestIdFilter();

    @Test
    void replacesAllowlistedRequestIdHeaderWithServerGeneratedHeaderValue() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Request-Id", "REQ-20260724_abc.123~trace");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            String header = ((MockHttpServletResponse) servletResponse).getHeader("X-Request-Id");
            assertThat(new RequestContext().requestId((MockHttpServletRequest) servletRequest)).isEqualTo(header);
        });

        String header = response.getHeader("X-Request-Id");
        assertThat(header).isNotEqualTo("REQ-20260724_abc.123~trace");
        assertThat(header).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }

    @Test
    void fallsBackToGeneratedUuidWhenRequestIdHeaderContainsHttpHeaderControlCharacters() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Request-Id", "safe\r\nSet-Cookie: injected=true");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            String header = ((MockHttpServletResponse) servletResponse).getHeader("X-Request-Id");
            assertThat(new RequestContext().requestId((MockHttpServletRequest) servletRequest)).isEqualTo(header);
        });

        String header = response.getHeader("X-Request-Id");
        assertThat(header).isNotEqualTo("safe\r\nSet-Cookie: injected=true");
        assertThat(header).doesNotContain("\r", "\n", "Set-Cookie");
        assertThat(header).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }
}
