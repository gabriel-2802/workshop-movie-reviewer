package com.workshop.movies.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/** Puts requestId and user in the MDC and writes one access-log line per request. */
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Pattern SAFE_REQUEST_ID = Pattern.compile("[A-Za-z0-9-]{1,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // validated against a pattern: otherwise a client could inject newlines / fake log lines
        String requestId = Optional.ofNullable(request.getHeader("X-Request-Id"))
                .filter(id -> SAFE_REQUEST_ID.matcher(id).matches())
                .orElseGet(() -> UUID.randomUUID().toString().substring(0, 8));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = Objects.nonNull(auth) && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())
                ? auth.getName() : "anonymous";
        long start = System.nanoTime();
        MDC.put("requestId", requestId);
        MDC.put("user", user);
        response.setHeader("X-Request-Id", requestId);
        try {
            chain.doFilter(request, response);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.info("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), response.getStatus(), ms);
            MDC.clear();   // Tomcat reuses threads
        }
    }
}
