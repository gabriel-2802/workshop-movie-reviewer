package com.workshop.movies.dto.review;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long movieId, Long userId, Integer grade, String comment,
                             LocalDateTime createdAt) {
}
