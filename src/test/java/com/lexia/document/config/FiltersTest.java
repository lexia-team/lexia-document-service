package com.lexia.document.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class FiltersTest {

    @Test
    @DisplayName("RequestTraceFilter should generate a traceId and return it in the response header")
    void traceFilterGeneratesTraceId() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new RequestTraceFilter().doFilter(new MockHttpServletRequest("GET", "/api/v1/documents"),
                response, new MockFilterChain());

        assertThat(response.getHeader(RequestTraceFilter.TRACE_HEADER)).isNotBlank();
    }

    @Test
    @DisplayName("RequestTraceFilter should reuse the X-Request-Id sent by the gateway")
    void traceFilterReusesIncomingId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/documents");
        request.addHeader(RequestTraceFilter.TRACE_HEADER, "abc-123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        new RequestTraceFilter().doFilter(request, response, new MockFilterChain());

        assertThat(response.getHeader(RequestTraceFilter.TRACE_HEADER)).isEqualTo("abc-123");
    }

    @Test
    @DisplayName("GatewayTokenFilter is disabled when no token is configured")
    void gatewayFilterDisabledByDefault() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new GatewayTokenFilter("").doFilter(new MockHttpServletRequest("GET", "/api/v1/documents"),
                response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("GatewayTokenFilter should reject /api requests without the token (401)")
    void gatewayFilterRejectsMissingToken() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new GatewayTokenFilter("secret").doFilter(new MockHttpServletRequest("GET", "/api/v1/documents"),
                response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    @DisplayName("GatewayTokenFilter should accept a valid token and ignore non-API paths")
    void gatewayFilterAcceptsValidToken() throws Exception {
        MockHttpServletRequest valid = new MockHttpServletRequest("GET", "/api/v1/documents");
        valid.addHeader(GatewayTokenFilter.TOKEN_HEADER, "secret");
        MockHttpServletResponse validResponse = new MockHttpServletResponse();
        new GatewayTokenFilter("secret").doFilter(valid, validResponse, new MockFilterChain());
        assertThat(validResponse.getStatus()).isEqualTo(200);

        MockHttpServletResponse healthResponse = new MockHttpServletResponse();
        new GatewayTokenFilter("secret").doFilter(new MockHttpServletRequest("GET", "/actuator/health"),
                healthResponse, new MockFilterChain());
        assertThat(healthResponse.getStatus()).isEqualTo(200);
    }
}
