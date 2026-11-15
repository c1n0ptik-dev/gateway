package com.darii.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import jakarta.servlet.http.HttpServletRequest;

public interface ProxyService {
    ResponseEntity<byte[]> forwardRequest(HttpServletRequest request,
            HttpHeaders headers,
            byte[] body);
}
