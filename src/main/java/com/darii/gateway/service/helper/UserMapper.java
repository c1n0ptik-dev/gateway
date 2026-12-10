package com.darii.gateway.service.helper;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.darii.gateway.entity.RoleEntity;
import com.darii.gateway.entity.UserEntity;
import com.darii.gateway.model.User;
import com.darii.gateway.model.Enum.Role;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserMapper {
    private final RoleMapper roleMapper;

    public UserEntity toEntity(User user, Set<RoleEntity> rolesEntities) {
        if (user == null) {
            return null;
        }

        return UserEntity.builder().email(user.getEmail())
                .hashedPassword(user.getHashedPassword()).roles(rolesEntities).build();
    }

    public User toUser(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }

        Set<Role> roles = userEntity.getRoles().stream().map(roleMapper::toEnum).collect(Collectors.toSet());

        return User.builder().id(userEntity.getId()).email(userEntity.getEmail())
                .hashedPassword(userEntity.getHashedPassword()).roles(roles).build();
    }
}
