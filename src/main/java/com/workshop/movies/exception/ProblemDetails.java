package com.workshop.movies.exception;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.net.URI;
import java.time.Instant;
import java.util.Objects;

/** The one place that gives every error body the same shape (advice and security handlers both use it). */
public final class ProblemDetails {
    public static final String FORBIDDEN_DETAIL = "You do not have permission to perform this action";

    private ProblemDetails() {
    }

    public static ProblemDetail of(HttpStatus status, String detail, String uri) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        decorate(problem, uri);
        return problem;
    }

    public static void decorate(ProblemDetail problem, String uri) {
        problem.setInstance(URI.create(uri));
        problem.setProperty("timestamp", Instant.now());
        String requestId = MDC.get("requestId");
        if (Objects.nonNull(requestId)) {
            problem.setProperty("requestId", requestId);
        }
    }
}
