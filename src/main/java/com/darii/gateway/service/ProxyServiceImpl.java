package com.darii.gateway.service;

import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.RequestBodySpec;

import com.darii.gateway.model.RouteDefinition;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProxyServiceImpl implements ProxyService {

    private final UrlFormatService urlFormatService;
    private final HeadersFilterService headersFilterService;
    private final RestClient restClient;
    private final RouteResolver routeResolver;

    public ResponseEntity<byte[]> forwardRequest(HttpServletRequest request, HttpHeaders headers,
            byte[] body) {
        Optional<RouteDefinition> route = routeResolver.findRoute(request.getRequestURI());

        if (!route.isEmpty()) {
            String formattedUrl = urlFormatService.formatUrl(request, route.get().uri());

            HttpHeaders requestHeaders = headersFilterService.cleanHeaders(headers);

            RequestBodySpec requestSpec = restClient.method(HttpMethod.valueOf(request.getMethod())).uri(
                    formattedUrl).headers(values -> values.addAll(requestHeaders));

            if (body != null) {
                requestSpec.body(body);
            }

            return requestSpec.exchange((req, res) -> ResponseEntity
                    .status(res.getStatusCode()).headers(headersFilterService.cleanHeaders(res.getHeaders()))
                    .body(res.bodyTo(byte[].class)));
        } else {
            return ResponseEntity.status(404).build();
        }

    }

}
