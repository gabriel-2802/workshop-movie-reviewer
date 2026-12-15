package com.workshop.movies.dto.review;

public record ReviewRequest(Long movieId, Long userId, Integer grade, String comment) {
}
