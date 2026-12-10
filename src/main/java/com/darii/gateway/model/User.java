package com.darii.gateway.model;

import java.util.Set;

import com.darii.gateway.model.Enum.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class User {
    private Long id;
    private String email;
    private String hashedPassword;
    private Set<Role> roles;
}
