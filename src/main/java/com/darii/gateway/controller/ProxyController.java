package com.darii.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ProxyController {
    private static final String BASE_URL = "http://localhost:8081/";
    private static final String PREFIX = "/echo";
    private final RestClient restClient;

    @RequestMapping(PREFIX + "/**")
    public String echoCheck(HttpServletRequest request) {
        String requestUrl = BASE_URL;

        if (request.getRequestURI().length() > PREFIX.length() + 1) {
            requestUrl += request.getRequestURI().substring(PREFIX.length() + 1);
        }

        if (request.getQueryString() != null) {
            requestUrl += "?" + request.getQueryString();
        }

        ResponseEntity<String> response = restClient.get().uri(requestUrl).retrieve().toEntity(String.class);

        return response.getBody();
    }
}
