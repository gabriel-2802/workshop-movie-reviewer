package com.workshop.movies.dto.movie;

public record MovieRequest(
        String title,
        String director,
        Integer releaseYear,
        String genre,
        String description) {
}
