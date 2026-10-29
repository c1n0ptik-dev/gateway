package com.darii.gateway.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;

@Service
public class HeadersFilterService {

    private static final List<String> SKIP_HEADERS = List.of("connection", "keep-alive", "transfer-encoding",
            "te", "upgrade", "proxy-authorization", "proxy-authenticate", "trailer", "host", "content-length");

    public HttpHeaders cleanHeaders(HttpHeaders headers) {
        var filteredHeaders = HttpHeaders.copyOf(headers);

        for (var header : SKIP_HEADERS) {
            filteredHeaders.remove(header);
        }

        return filteredHeaders;
    }
}
