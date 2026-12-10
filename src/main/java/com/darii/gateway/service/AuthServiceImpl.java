package com.darii.gateway.service;

import java.util.Locale;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.darii.gateway.config.property.JwtProperties;
import com.darii.gateway.exception.BadCredentialsExcepiton;
import com.darii.gateway.model.User;
import com.darii.gateway.model.DTO.LoginRequest;
import com.darii.gateway.model.DTO.LoginResponse;
import com.darii.gateway.model.DTO.RegisterRequest;
import com.darii.gateway.model.Enum.Role;
import com.darii.gateway.service.interfaces.AuthService;

import jakarta.transaction.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final JwtProperties jwtProperties;
    private final UserManagerService userManagerService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    private static final String DUMMY_TEXT = "DummyPass_!9xQ#7vL$2mK@8zP";
    private final String dummyHash;

    public AuthServiceImpl(JwtProperties jwtProperties, UserManagerService userManagerService,
            PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.jwtProperties = jwtProperties;
        this.userManagerService = userManagerService;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;

        dummyHash = passwordEncoder.encode(DUMMY_TEXT);
    }

    @Transactional
    public void register(RegisterRequest registerRequest) {
        String formattedEmail = normalizeEmail(registerRequest.email());

        String hashedPassword = passwordEncoder.encode(registerRequest.password());

        User user = User.builder().email(formattedEmail).hashedPassword(hashedPassword).roles(Set.of(Role.USER))
                .build();

        userManagerService.save(user);

    }

    public LoginResponse login(LoginRequest loginRequest) {
        String formattedEmail = normalizeEmail(loginRequest.email());
        User user = userManagerService.findByEmail(formattedEmail);

        if (user == null) {
            passwordEncoder.matches(loginRequest.password(), dummyHash);
            throw new BadCredentialsExcepiton(formattedEmail);
        }

        if (!passwordEncoder.matches(loginRequest.password(), user.getHashedPassword())) {
            throw new BadCredentialsExcepiton(formattedEmail);
        }

        String jwt = tokenService.generate(user);

        return new LoginResponse(jwt, jwtProperties.expiration().toSeconds());
    }

    private String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT).trim();
    }
}
