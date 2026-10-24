package com.darii.gateway.model;

import java.util.UUID;

import lombok.Getter;

@Getter
public class Connection {
    private final UUID connectionId = UUID.randomUUID();

    public void createConnection() {
    }

    public void closeConnection() {
    }
}
