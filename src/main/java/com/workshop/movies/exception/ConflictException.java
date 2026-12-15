package com.workshop.movies.exception;

public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(message);
    }
}
