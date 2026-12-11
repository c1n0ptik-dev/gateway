package com.darii.gateway.model;

import java.util.Set;

import com.darii.gateway.model.Enum.Role;

public record AuthenticatedUser(String sub, Set<Role> roles) {

}
