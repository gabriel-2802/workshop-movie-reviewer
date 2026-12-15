package com.workshop.movies.dto.movie;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MovieRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 100) String director,
        @Min(1888) @Max(2100) Integer releaseYear,
        @Size(max = 50) String genre,
        @Size(max = 2000) String description) {
}
