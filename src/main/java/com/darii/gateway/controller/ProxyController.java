package com.darii.gateway.controller;

import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.darii.gateway.service.ProxyService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ProxyController {
    private final ProxyService proxyService;

    @RequestMapping("/echo/**")
    public String forwardRequest(HttpServletRequest request,
            @RequestHeader(required = false) MultiValueMap<String, String> headers) {
        String response = proxyService.forwardRequest(request, headers);

        return response;
    }
}
