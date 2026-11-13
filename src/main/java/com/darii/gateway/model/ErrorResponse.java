package com.darii.gateway.model;

import java.sql.Timestamp;

public record ErrorResponse(String error, String message, String path, Timestamp timestamp) {
}
