import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.List;

import com.darii.gateway.model.RouteDefinition;
import com.darii.gateway.model.Enum.AccessType;
import com.darii.gateway.service.RouteResolverService;
import org.junit.jupiter.api.Test;

import com.darii.gateway.config.property.GatewayProperties;

public class RouteResolverTests {

    @Test
    void findRoute_EchoRequestTest() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_1", "/echo", "http://locahost:echo_port", AccessType.PUBLIC,
                        null));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echo");

        assertEquals(routes.get(0), result);
    }

    @Test
    void findRoute_InvalidUriTest() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_2", "/echo", "http://locahost:echo_port",
                        AccessType.PUBLIC,
                        null));

        var routeResolver = createRouteResolver(routes);

        assertNull(routeResolver.findRoute("/echoes/123"));
    }

    @Test
    void findRoute_EchoLongerRequestUriTest() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_3", "/echo", "http://locahost:echo_port",
                        AccessType.PUBLIC,
                        null));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echo/something");

        assertNotNull(result);
        assertEquals(routes.get(0), result);
    }

    @Test
    void findRoute_NoValidRouteMatch() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("job", "/job", "http://locahost:job_port",
                        AccessType.PUBLIC,
                        null),
                new RouteDefinition("time", "/time", "http://locahost:time_port",
                        AccessType.PUBLIC,
                        null),
                new RouteDefinition("stats", "/stats", "http://locahost:stats_port",
                        AccessType.PUBLIC,
                        null));

        var routeResolver = createRouteResolver(routes);

        assertNull(routeResolver.findRoute("/not_exists"));
    }

    @Test
    void findRoute_MultipleRoutesMatches() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_short", "/echo", "http://locahost:echo_port",
                        AccessType.PUBLIC,
                        null),
                new RouteDefinition("echo_long", "/echo/close/123",
                        "http://locahost:echo_port",
                        AccessType.PUBLIC,
                        null),
                new RouteDefinition("echo_middle", "/echo/close",
                        "http://locahost:echo_port", AccessType.PUBLIC, null));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echo/close/123/456");

        assertNotNull(result);
        assertEquals("/echo/close/123", result.prefix());
        assertEquals("echo_long", result.id());
    }

    private RouteResolverService createRouteResolver(List<RouteDefinition> routes) {
        GatewayProperties props = new GatewayProperties(routes);
        RouteResolverService routeResolver = new RouteResolverService(props);

        return routeResolver;
    }
}
