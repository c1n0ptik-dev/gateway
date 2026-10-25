package com.darii.gateway.service;

import org.springframework.util.MultiValueMap;

import jakarta.servlet.http.HttpServletRequest;

public interface ProxyService {
    String forwardRequest(HttpServletRequest request, MultiValueMap<String, String> headers);
}
