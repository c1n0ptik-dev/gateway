package com.darii.gateway.config.property;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.darii.gateway.model.RouteDefinition;

@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(List<RouteDefinition> routes, RateLimit rateLimit) {

    public record RateLimit(Map<String, Policy> auth) {

    }

    public record Policy(Duration window, Integer limit) {
    }
}
