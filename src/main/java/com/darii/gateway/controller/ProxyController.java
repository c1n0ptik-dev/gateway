package com.darii.gateway.controller;

import org.springframework.http.HttpHeaders;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.darii.gateway.service.interfaces.ProxyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ProxyController {
    private final ProxyService proxyService;

    @RequestMapping("/echo")
    public ResponseEntity<byte[]> forwardRequest(HttpServletRequest request,
            @RequestHeader(required = false) HttpHeaders headers,
            @RequestBody(required = false) byte[] body) {
        ResponseEntity<byte[]> response = proxyService.forwardRequest(request, headers, body);

        return response;
    }
}
