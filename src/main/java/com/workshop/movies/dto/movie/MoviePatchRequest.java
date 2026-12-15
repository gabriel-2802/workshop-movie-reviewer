package com.workshop.movies.dto.movie;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** PATCH: every field is optional, but whatever is sent must be valid. */
public record MoviePatchRequest(
        @Size(min = 1, max = 200) String title,
        @Size(max = 100) String director,
        @Min(1888) @Max(2100) Integer releaseYear,
        @Size(max = 50) String genre,
        @Size(max = 2000) String description) {
}
