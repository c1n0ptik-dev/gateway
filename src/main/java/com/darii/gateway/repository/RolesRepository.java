package com.darii.gateway.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import com.darii.gateway.entity.RoleEntity;
import com.darii.gateway.model.Enum.Role;

public interface RolesRepository extends JpaRepository<RoleEntity, Integer> {
    public Set<RoleEntity> findByRoleIn(Collection<Role> roles);

    public Optional<RoleEntity> findByRole(Role role);
}
