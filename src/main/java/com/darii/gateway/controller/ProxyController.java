package com.darii.gateway.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ProxyController {
    private static final String BASE_URL = "http://localhost:8081/";
    private static final String PREFIX = "/echo";

    @RequestMapping(PREFIX + "/**")
    public String echoCheck(HttpServletRequest request) {
        String requestUrl = BASE_URL;

        if (request.getRequestURI().length() > PREFIX.length() + 1) {
            requestUrl += request.getRequestURI().substring(PREFIX.length() + 1);
        }

        if (request.getQueryString() != null) {
            requestUrl += "?" + request.getQueryString();
        }

        return requestUrl;
    }
}
