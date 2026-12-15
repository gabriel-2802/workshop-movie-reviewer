package com.workshop.movies.dto.movie;

public record MovieResponse(
        Long id,
        String title,
        String director,
        Integer releaseYear,
        String genre,
        String description) {
}
