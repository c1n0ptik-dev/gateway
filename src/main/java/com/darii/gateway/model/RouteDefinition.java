package com.darii.gateway.model;

import java.time.Duration;
import java.util.List;

import com.darii.gateway.model.Enum.AccessType;
import com.darii.gateway.model.Enum.Role;

public record RouteDefinition(String id, String prefix, String uri, AccessType accessType, List<Role> roles,
        Duration window, Integer limit) {

    private static final Duration DEFAULT_DURATION = Duration.ofSeconds(60);
    private static final Integer DEFAULT_LIMIT = 20;

    public RouteDefinition {
        if (accessType == null) {
            accessType = AccessType.AUTHENTICATED;
        }

        if (accessType == AccessType.ROLES && (roles == null || roles.isEmpty())) {
            throw new IllegalArgumentException("Roles must be set when accessType is ROLES");
        }

        if (window == null)
            window = DEFAULT_DURATION;
        if (limit == null)
            limit = DEFAULT_LIMIT;

        if (!window.isPositive() || limit <= 0) {
            throw new IllegalArgumentException("Incorrect values for rate limits");
        }
    }
}
