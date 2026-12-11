package com.darii.gateway.filter;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.darii.gateway.exception.InvalidTokenException;
import com.darii.gateway.model.AuthenticatedUser;
import com.darii.gateway.model.ErrorResponse;
import com.darii.gateway.model.RouteDefinition;
import com.darii.gateway.model.Enum.AccessType;
import com.darii.gateway.service.RouteResolverService;
import com.darii.gateway.service.TokenService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class AuthFilter extends OncePerRequestFilter {
    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final RouteResolverService routeResolverService;
    private final TokenService tokenService;
    private static final String AUTH_ROUTE = "/auth/";
    private static final String REQUEST_ROUTE = "requestRoute";
    private static final String PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        RouteDefinition route = routeResolverService.findRoute(request.getRequestURI());
        AuthenticatedUser claims = null;

        if (route == null) {
            errorResponse("No route found for this path", request.getRequestURI(), HttpStatus.NOT_FOUND,
                    response);
            return;
        }
        if (route.accessType() != AccessType.PUBLIC) {
            String header = request.getHeader("Authorization");

            if (header == null || !header.startsWith(PREFIX)) {
                errorResponse("Missing or invalid token", request.getRequestURI(), HttpStatus.UNAUTHORIZED, response);
                return;
            }

            String jwt = header.substring(PREFIX.length());

            try {
                claims = tokenService.parse(jwt);

                if (route.accessType() == AccessType.ROLES
                        && Collections.disjoint(claims.roles(), route.roles())) {
                    errorResponse("Insufficient permissions", request.getRequestURI(), HttpStatus.FORBIDDEN, response);
                    return;
                }

            } catch (InvalidTokenException ex) {
                errorResponse("Missing or invalid token", request.getRequestURI(), HttpStatus.UNAUTHORIZED, response);
                return;
            }
        }

        HttpServletRequest wrapped = new RequestWrapper(request, claims);

        wrapped.setAttribute(REQUEST_ROUTE, route);
        filterChain.doFilter(wrapped, response);
    }

    @Override
    public boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith(AUTH_ROUTE);
    }

    private HttpServletResponse errorResponse(String message, String path, HttpStatus status,
            HttpServletResponse response)
            throws IOException {

        ErrorResponse errorResponse = new ErrorResponse(status.getReasonPhrase(), message, path,
                Timestamp.from(Instant.now(clock)));
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), errorResponse);

        return response;
    }

    public String getRequestRoute() {
        return REQUEST_ROUTE;
    }

}
