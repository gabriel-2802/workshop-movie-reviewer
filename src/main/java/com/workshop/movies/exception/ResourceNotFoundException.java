package com.workshop.movies.exception;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " " + id + " not found");
    }
}
