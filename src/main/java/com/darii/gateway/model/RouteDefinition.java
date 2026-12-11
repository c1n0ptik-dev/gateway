package com.darii.gateway.model;

import java.util.List;

import com.darii.gateway.model.Enum.AccessType;
import com.darii.gateway.model.Enum.Role;

public record RouteDefinition(String id, String prefix, String uri, AccessType accessType, List<Role> roles) {
    public RouteDefinition {
        if (accessType == AccessType.ROLES && roles == null) {
            throw new IllegalArgumentException("roles must be set when accessType is ROLES");
        }
    }
}
