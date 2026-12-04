package com.darii.gateway.config.property;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.darii.gateway.model.RouteDefinition;

@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(List<RouteDefinition> routes) {
}
