package com.darii.gateway.service;

import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class UrlFormatService {

    public String formatUrl(HttpServletRequest request, String baseUri) {
        String formattedUrl = baseUri;

        if (request.getRequestURI().length() > 1) {
            formattedUrl += request.getRequestURI().substring(1);
        }

        if (request.getQueryString() != null) {
            formattedUrl += "?" + request.getQueryString();
        }
        return formattedUrl;
    }
}