package com.workshop.movies.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** PATCH: null means "leave unchanged"; Min/Max/Size accept null. */
public record ReviewPatchRequest(
        @Min(1) @Max(10) Integer grade,
        @Size(max = 1000) String comment) {
}
