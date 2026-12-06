package com.darii.gateway.model.DTO;

public record LoginResponse(String tokenType, String token, Long expiresIn) {
    public LoginResponse(String token, Long expiresIn) {
        this("Bearer", token, expiresIn);
    }
}