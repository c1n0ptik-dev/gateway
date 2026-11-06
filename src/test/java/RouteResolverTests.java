import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;

import com.darii.gateway.model.RouteDefinition;
import com.darii.gateway.service.RouteResolver;
import org.junit.jupiter.api.Test;

import com.darii.gateway.model.GatewayProperties;

public class RouteResolverTests {

    @Test
    void findRoute_EchoRequestTest() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_1", "/echo", "http://locahost:echo_port"));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echo");

        assertTrue(result.isPresent());
        assertEquals(routes.get(0), result.get());
    }

    @Test
    void findRoute_InvalidUriTest() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_2", "/echo", "http://locahost:echo_port"));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echoes/123");

        assertTrue(result.isEmpty());
    }

    @Test
    void findRoute_EchoLongerRequestUriTest() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_3", "/echo", "http://locahost:echo_port"));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echo/something");

        assertTrue(result.isPresent());
        assertEquals(routes.get(0), result.get());
    }

    @Test
    void findRoute_NoValidRouteMatch() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("job", "/job", "http://locahost:job_port"),
                new RouteDefinition("time", "/time", "http://locahost:time_port"),
                new RouteDefinition("stats", "/stats", "http://locahost:stats_port"));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/weather");

        assertTrue(result.isEmpty());
    }

    @Test
    void findRoute_MultipleRoutesMatches() {
        List<RouteDefinition> routes = List.of(
                new RouteDefinition("echo_short", "/echo", "http://locahost:echo_port"),
                new RouteDefinition("echo_long", "/echo/close/123", "http://locahost:echo_port"),
                new RouteDefinition("echo_middle", "/echo/close", "http://locahost:echo_port"));

        var routeResolver = createRouteResolver(routes);
        var result = routeResolver.findRoute("/echo/close/123/456");

        assertTrue(result.isPresent());
        assertEquals("/echo/close/123", result.get().prefix());
        assertEquals("echo_long", result.get().id());
    }

    private RouteResolver createRouteResolver(List<RouteDefinition> routes) {
        GatewayProperties props = new GatewayProperties(routes);
        RouteResolver routeResolver = new RouteResolver(props);

        return routeResolver;
    }
}
