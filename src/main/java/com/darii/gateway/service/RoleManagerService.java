package com.darii.gateway.service;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.darii.gateway.entity.RoleEntity;
import com.darii.gateway.model.Enum.Role;
import com.darii.gateway.repository.RolesRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class RoleManagerService {
    private final RolesRepository rolesRepository;

    // TO DO: Change general runtime exception to custom one.
    public Set<RoleEntity> getRolesEntitiesIn(Set<Role> roles) {
        Set<RoleEntity> roleEntities = rolesRepository.findByRoleIn(roles);
        if (roles.size() != roleEntities.size()) {
            throw new RuntimeException("Some roles were not found");
        }

        return roleEntities;
    }
}
