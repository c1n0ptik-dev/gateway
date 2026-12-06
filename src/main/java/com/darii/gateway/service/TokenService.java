package com.darii.gateway.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.darii.gateway.config.property.JwtProperties;
import com.darii.gateway.exception.InvalidTokenException;
import com.darii.gateway.model.User;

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
                .issuer(jwtProperties.issuer())
                .expiration(Date.from(now.plus(jwtProperties.expiration())))
                .signWith(key).compact();

        return jwt;
    }

    public String parse(String token) {
        try {
            String sub = jwtParser.parseSignedClaims(token).getPayload().getSubject();
            if (sub == null || sub.isBlank()) {
                throw new InvalidTokenException("No sub");
            }

            return sub;

        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException(ex);
        }
    }
}
