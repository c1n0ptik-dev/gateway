package com.darii.gateway.service.helper;

import org.springframework.stereotype.Service;

import com.darii.gateway.entity.UserEntity;
import com.darii.gateway.model.User;

@Service
public class UserMapper {
    public UserEntity toEntity(User user) {
        if (user == null) {
            return null;
        }
        return UserEntity.builder().email(user.getEmail())
                .hashedPassword(user.getHashedPassword()).build();
    }

    public User toUser(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }
        return User.builder().id(userEntity.getId()).email(userEntity.getEmail())
                .hashedPassword(userEntity.getHashedPassword()).build();
    }
}
