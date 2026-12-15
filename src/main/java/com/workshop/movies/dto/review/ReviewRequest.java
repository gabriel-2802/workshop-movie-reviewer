package com.workshop.movies.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull Long movieId,
        @NotNull Long userId,
        @NotNull @Min(1) @Max(10) Integer grade,
        @Size(max = 1000) String comment) {
}
