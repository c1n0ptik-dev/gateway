package com.darii.gateway.exception;

public class EmailRegisteredException extends RuntimeException {
    public EmailRegisteredException(String email) {
        super(email);
    }
}
