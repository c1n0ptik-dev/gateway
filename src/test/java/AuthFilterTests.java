import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.darii.gateway.config.property.GatewayProperties;
import com.darii.gateway.exception.InvalidTokenException;
import com.darii.gateway.filter.AuthFilter;
import com.darii.gateway.model.RouteDefinition;
import com.darii.gateway.service.RouteResolverService;
import com.darii.gateway.service.TokenService;

import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.json.JsonMapper;

public class AuthFilterTests {
    private static final List<RouteDefinition> routes = List.of(
            new RouteDefinition("1", "/uri1", "/uri1", false),
            new RouteDefinition("2", "/uri2", "/uri2", true));

    @Test
    public void doFilterInternal_routeNotExists() throws Exception {

        AuthFilter authFilter = createAuthFilter(null);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/route_not_exists");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);

        assertNull(filterChain.getRequest());
        assertEquals(404, response.getStatus());
        assertTrue(response.getContentAsString().contains("No route found for this path"));

    }

    @Test
    public void doFilterInternal_noToken() throws Exception {
        AuthFilter authFilter = createAuthFilter(null);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/uri1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);

        assertNull(filterChain.getRequest());
        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Missing or invalid token"));
    }

    @Test
    public void doFilterInternal_publicRoute() throws Exception {
        AuthFilter authFilter = createAuthFilter(null);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/uri2");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);

        RouteDefinition route = (RouteDefinition) request.getAttribute(authFilter.getRequestRoute());
        HttpServletRequest forwarded = (HttpServletRequest) filterChain.getRequest();
        assertNull(forwarded.getHeader("X-User-Id"));
        assertEquals("/uri2", route.uri());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_garbageToken() throws Exception {
        AuthFilter authFilter = createAuthFilter(null);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/uri1");
        request.addHeader("Authorization", "Junk");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);

        assertNull(filterChain.getRequest());
        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Missing or invalid token"));
    }

    @Test
    public void doFilterInternal_invalidToken() throws Exception {
        TokenService tokenService = Mockito.mock(TokenService.class);
        when(tokenService.parse(any(String.class))).thenThrow(InvalidTokenException.class);

        AuthFilter authFilter = createAuthFilter(tokenService);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/uri1");
        request.addHeader("Authorization", "Bearer ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);

        assertNull(filterChain.getRequest());
        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Missing or invalid token"));
    }

    @Test
    public void doFilterInternal_validToken() throws Exception {
        TokenService tokenService = Mockito.mock(TokenService.class);
        when(tokenService.parse(any(String.class))).thenReturn("1");

        AuthFilter authFilter = createAuthFilter(tokenService);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/uri1");
        request.addHeader("Authorization", "Bearer something");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);

        verify(tokenService).parse("something");
        RouteDefinition route = (RouteDefinition) request.getAttribute(authFilter.getRequestRoute());
        HttpServletRequest forwarded = (HttpServletRequest) filterChain.getRequest();
        assertEquals("1", forwarded.getHeader("X-User-Id"));
        assertEquals("/uri1", route.uri());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_byPassAuth() throws Exception {
        AuthFilter authFilter = createAuthFilter(null);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/auth/login");
        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        authFilter.doFilter(request, response, filterChain);
        HttpServletRequest forwarded = (HttpServletRequest) filterChain.getRequest();
        assertNotNull(forwarded);
        assertNull(forwarded.getHeader("X-User-Id"));
    }

    private AuthFilter createAuthFilter(TokenService tokenService) {
        if (tokenService == null) {
            tokenService = Mockito.mock(TokenService.class);
        }

        GatewayProperties gatewayProperties = new GatewayProperties(routes);
        RouteResolverService routeResolverService = new RouteResolverService(gatewayProperties);
        return new AuthFilter(Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC),
                JsonMapper.builder().build(),
                routeResolverService, tokenService);
    }
}
