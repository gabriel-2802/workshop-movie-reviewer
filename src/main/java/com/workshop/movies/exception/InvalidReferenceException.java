package com.workshop.movies.exception;

public class InvalidReferenceException extends ApiException {
    public InvalidReferenceException(String message) {
        super(message);
    }
}
