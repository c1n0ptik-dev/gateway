package com.darii.gateway.service;

import org.springframework.stereotype.Service;

import com.darii.gateway.config.property.GatewayProperties;
import com.darii.gateway.exception.RouteNotFoundException;
import com.darii.gateway.model.RouteDefinition;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RouteResolverService {
    private final GatewayProperties gatewayProperties;

    public RouteDefinition findRoute(String requestUri) {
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

        if (result == null) {
            throw new RouteNotFoundException(requestUri);
        }
        return result;
    }
}
