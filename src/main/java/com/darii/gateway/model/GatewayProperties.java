package com.darii.gateway.model;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(List<RouteDefinition> routes) {
}
