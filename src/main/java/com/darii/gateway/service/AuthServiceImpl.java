package com.darii.gateway.service;

import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.darii.gateway.model.User;
import com.darii.gateway.model.DTO.LoginRequest;
import com.darii.gateway.model.DTO.LoginResponse;
import com.darii.gateway.model.DTO.RegisterRequest;
import com.darii.gateway.service.interfaces.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserManagerService userManagerService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public ResponseEntity<Void> register(RegisterRequest registerRequest) {
        String formattedEmail = registerRequest.email().toLowerCase(Locale.ROOT);

        String hashedPassword = passwordEncoder.encode(registerRequest.password());

        User user = User.builder().email(formattedEmail).hashedPassword(hashedPassword).build();
        userManagerService.save(user);

        return ResponseEntity.status(201).build();
    }

    public ResponseEntity<LoginResponse> login(LoginRequest loginRequest) {
        String formattedEmail = loginRequest.email().toLowerCase(Locale.ROOT);
        User user = userManagerService.findByEmail(formattedEmail);

        if (!passwordEncoder.matches(loginRequest.password(), user.getHashedPassword())) {
            throw new RuntimeException();
        }

        String jwt = tokenService.generate(user);

        return ResponseEntity.ok(new LoginResponse(jwt));
    }
}
