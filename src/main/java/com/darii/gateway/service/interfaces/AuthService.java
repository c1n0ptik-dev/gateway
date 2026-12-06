package com.darii.gateway.service.interfaces;

import com.darii.gateway.model.DTO.LoginRequest;
import com.darii.gateway.model.DTO.LoginResponse;
import com.darii.gateway.model.DTO.RegisterRequest;

public interface AuthService {

    void register(RegisterRequest registerRequest);

    LoginResponse login(LoginRequest loginRequest);

}