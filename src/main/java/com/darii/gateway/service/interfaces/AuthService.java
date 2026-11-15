package com.darii.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;

import com.darii.gateway.model.DTO.RegisterRequest;

public interface AuthService {

    ResponseEntity<Void> register(RegisterRequest registerRequest);

}