package com.darii.gateway.service;

import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProxyServiceImpl implements ProxyService {

    private static final Set<String> SKIP_HEADERS = Set.of("connection", "keep-alive", "transfer-encoding",
            "te", "upgrade", "proxy-authorization", "proxy-authenticate", "trailer", "host", "content-length");

    private final UrlFormatService urlFormatService;
    private final RestClient restClient;

    public String forwardRequest(HttpServletRequest request, MultiValueMap<String, String> headers) {
        String formattedUrl = urlFormatService.formatUrl(request);

        headers.keySet().removeIf(h -> SKIP_HEADERS.contains(h.toLowerCase()));

        HttpHeaders httpHeaders = HttpHeaders.copyOf(headers);

        ResponseEntity<String> response = restClient.method(HttpMethod.valueOf(request.getMethod())).uri(
                formattedUrl).headers(values -> values.addAll(httpHeaders))
                .retrieve().toEntity(String.class);

        return response.getBody();
    }

}
