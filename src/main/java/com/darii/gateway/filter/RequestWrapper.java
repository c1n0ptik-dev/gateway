package com.darii.gateway.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.darii.gateway.model.AuthenticatedUser;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class RequestWrapper extends HttpServletRequestWrapper {
    private static final String OLD_X_USER = "x-user-";
    private static final String AUTHORIZATION = "authorization";
    private static final String NEW_HEADER_ID = "X-User-Id";
    private static final String NEW_HEADER_ROLES = "X-User-Roles";
    private final String sub;
    private final String roles;

    public RequestWrapper(HttpServletRequest request, AuthenticatedUser claims) {
        super(request);

        if (claims == null) {
            this.sub = null;
            this.roles = null;
        } else {
            this.sub = claims.sub();

            this.roles = claims.roles().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
        }

    }

    @Override
    public String getHeader(String name) {

        if (name.equalsIgnoreCase(NEW_HEADER_ROLES) && roles.isBlank()) {
            return roles;
        }

        else if (name.equalsIgnoreCase(NEW_HEADER_ID)) {
            return sub;
        }

        else if (isHidden(name)) {
            return null;
        }

        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        if (name.equalsIgnoreCase(NEW_HEADER_ID) && sub != null) {
            return Collections.enumeration(List.of(sub));
        } else if (name.equalsIgnoreCase(NEW_HEADER_ROLES) && roles != null && !roles.isBlank()) {
            return Collections.enumeration(List.of(roles));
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
            updatedHeaders.add(NEW_HEADER_ID);
        }

        if (roles != null && !roles.isBlank()) {
            updatedHeaders.add(NEW_HEADER_ROLES);
        }

        return Collections.enumeration(updatedHeaders);
    }

    private boolean isHidden(String name) {
        String lowerName = name.toLowerCase(Locale.ROOT);

        return lowerName.equals(AUTHORIZATION) || lowerName.startsWith(OLD_X_USER);
    }
}
