package com.darii.gateway.service.helper;

import org.springframework.stereotype.Component;

import com.darii.gateway.entity.RoleEntity;
import com.darii.gateway.model.Enum.Role;

@Component
public class RoleMapper {

    public Role toEnum(RoleEntity roleEntity) {
        return roleEntity.getRole();
    }
}
