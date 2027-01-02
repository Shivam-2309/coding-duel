package com.codingduel.backend.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Set;

/**
 * Bina login ke khule endpoints. Naya kholna ho toh bas ENDPOINTS mein ek line jodo.
 * Jo yahan nahi hai, woh band hai.
 */
public final class PublicEndpoints {

    private static final Set<RequestMatcher> ENDPOINTS = Set.of(
            endpoint(HttpMethod.GET, "/api/problems/**"),
            endpoint(HttpMethod.POST, "/api/auth/signup"),
            endpoint(HttpMethod.POST, "/api/auth/login")
    );

    private PublicEndpoints() {
    }

    public static RequestMatcher[] matchers() {
        return ENDPOINTS.toArray(RequestMatcher[]::new);
    }

    private static RequestMatcher endpoint(HttpMethod method, String path) {
        return PathPatternRequestMatcher.withDefaults().matcher(method, path);
    }
}
