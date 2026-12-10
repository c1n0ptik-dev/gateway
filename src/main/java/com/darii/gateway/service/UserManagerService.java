package com.darii.gateway.service;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.darii.gateway.entity.RoleEntity;
import com.darii.gateway.entity.UserEntity;
import com.darii.gateway.exception.EmailRegisteredException;
import com.darii.gateway.model.User;
import com.darii.gateway.repository.UserRepository;
import com.darii.gateway.service.helper.UserMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserManagerService {
    private final UserRepository userRepository;
    private final RoleManagerService roleManagerService;
    private final UserMapper userMapper;
    private final String SQL_CONSTRAINT_CODE = "23505";

    public void save(User user) {
        try {
            Set<RoleEntity> rolesEntities = roleManagerService.getRolesEntitiesIn(user.getRoles());
            UserEntity userEntity = userMapper.toEntity(user, rolesEntities);
            userRepository.saveAndFlush(userEntity);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sqlEx) {

                if ((SQL_CONSTRAINT_CODE).equals(sqlEx.getSQLState())) {
                    throw new EmailRegisteredException(user.getEmail());
                }
            }
            throw ex;
        }
    }

    public User findByEmail(String email) {
        Optional<UserEntity> userEntity = userRepository.findByEmail(email);

        if (userEntity.isEmpty()) {
            return null;
        }

        return userMapper.toUser(userEntity.get());
    }
}
