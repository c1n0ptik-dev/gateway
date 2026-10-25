package com.darii.gateway.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class UrlFormatService {

    @Value("${base.url}")
    private String BASE_URL;

    public String formatUrl(HttpServletRequest request) {
        String formattedUrl = BASE_URL;

        if (request.getRequestURI().length() > 1) {
            formattedUrl += request.getRequestURI().substring(1);
        }

        System.out.println(formattedUrl);

        if (request.getQueryString() != null) {
            formattedUrl += "?" + request.getQueryString();
        }
        return formattedUrl;
    }
}