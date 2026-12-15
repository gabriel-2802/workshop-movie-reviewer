package com.workshop.movies.exception;

/** Base for domain errors. Unchecked, so @Transactional rolls back by default. */
public abstract class ApiException extends RuntimeException {
    protected ApiException(String message) {
        super(message);
    }
}
