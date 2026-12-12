package com.darii.gateway.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.darii.gateway.config.property.JwtProperties;
import com.darii.gateway.exception.InvalidTokenException;
import com.darii.gateway.model.AuthenticatedUser;
import com.darii.gateway.model.User;
import com.darii.gateway.model.Enum.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class TokenService {
    private final JwtProperties jwtProperties;
    private final Clock clock;
    private final SecretKey key;
    private final JwtParser jwtParser;
    private static final String JWT_ROLES = "roles";

    public TokenService(JwtProperties jwtProperties, Clock clock) {
        this.clock = clock;
        this.jwtProperties = jwtProperties;
        key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret()));
        jwtParser = Jwts.parser().verifyWith(key).requireIssuer(jwtProperties.issuer()).clock(() -> {
            return Date.from(Instant.now(clock));
        }).build();
    }

    public String generate(User user) {
        Instant now = Instant.now(clock);

        String jwt = Jwts.builder().issuedAt(Date.from(now)).subject(user.getId().toString())
                .claim(JWT_ROLES, user.getRoles().stream().map((role) -> role.name()).toList())
                .issuer(jwtProperties.issuer())
                .expiration(Date.from(now.plus(jwtProperties.expiration())))
                .signWith(key).compact();

        return jwt;
    }

    public AuthenticatedUser parse(String token) {
        try {
            Claims payload = jwtParser.parseSignedClaims(token).getPayload();
            String sub = payload.getSubject();
            Set<Role> roles = getRoles(payload);

            if (sub == null || sub.isBlank()) {
                throw new InvalidTokenException("No sub");
            }

            return new AuthenticatedUser(sub, roles);

        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException(ex);
        }
    }

    private Set<Role> getRoles(Claims payload) {
        Object raw = payload.get(JWT_ROLES);

        if (!(raw instanceof List<?> list)) {
            return new HashSet<>();
        }

        Set<Role> roles = new HashSet<Role>();

        for (var r : list) {
            String roleString = String.valueOf(r);

            try {
                Role role = Role.valueOf(roleString);
                roles.add(role);
            } catch (IllegalArgumentException ex) {
            }
        }

        return roles;
    }
}
