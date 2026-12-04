package com.darii.gateway.config.property;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Size;

@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(@Size(min = 32) String secret, String issuer, Duration expiration) {
    @Override
    public String toString() {
        return issuer + " " + expiration;
    }
}
