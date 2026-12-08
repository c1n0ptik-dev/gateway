package com.darii.gateway.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class RequestWrapper extends HttpServletRequestWrapper {
    private static final String OLD_X_USER = "x-user-";
    private static final String AUTHORIZATION = "authorization";
    private static final String NEW_HEADER = "X-User-Id";
    private final String sub;

    public RequestWrapper(HttpServletRequest request, String sub) {
        super(request);
        this.sub = sub;
    }

    @Override
    public String getHeader(String name) {
        if (name.equalsIgnoreCase(NEW_HEADER)) {
            return sub;
        }

        else if (isHidden(name)) {
            return null;
        }

        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        if (name.equalsIgnoreCase(NEW_HEADER) && sub != null) {
            List<String> headers = List.of(sub);
            return Collections.enumeration(headers);
        }
        if (isHidden(name)) {
            return Collections.emptyEnumeration();
        }

        return super.getHeaders(name);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        List<String> updatedHeaders = new ArrayList<>();

        for (String header : Collections.list(super.getHeaderNames())) {
            if (!isHidden(header)) {
                updatedHeaders.add(header);
            }
        }

        if (sub != null) {
            updatedHeaders.add(NEW_HEADER);
        }

        return Collections.enumeration(updatedHeaders);
    }

    private boolean isHidden(String name) {
        String lowerName = name.toLowerCase(Locale.ROOT);

        return lowerName.equals(AUTHORIZATION) || lowerName.startsWith(OLD_X_USER);
    }

}
