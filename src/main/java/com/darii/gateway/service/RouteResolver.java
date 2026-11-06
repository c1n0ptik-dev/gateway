package com.darii.gateway.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.darii.gateway.model.GatewayProperties;
import com.darii.gateway.model.RouteDefinition;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RouteResolver {
    private final GatewayProperties gatewayProperties;

    public Optional<RouteDefinition> findRoute(String requestUri) {
        var routes = gatewayProperties.routes();
        RouteDefinition result = null;

        for (var route : routes) {
            if (route.prefix().equals(requestUri)
                    || requestUri.startsWith(route.prefix() + '/')) {
                if (result == null || route.prefix().length() > result.prefix().length()) {
                    result = route;
                }
            }
        }

        return result != null ? Optional.of(result) : Optional.empty();
    }
}
