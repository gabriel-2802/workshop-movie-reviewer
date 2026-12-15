package com.workshop.movies.dto.auth;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
