package com.workshop.movies.mapper;

import com.workshop.movies.dto.movie.MoviePatchRequest;
import com.workshop.movies.dto.movie.MovieRequest;
import com.workshop.movies.dto.movie.MovieResponse;
import com.workshop.movies.model.Movie;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class MovieMapper {

    public MovieResponse toResponse(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDirector(),
                movie.getReleaseYear(), movie.getGenre(), movie.getDescription());
    }

    public Movie toEntity(MovieRequest request) {
        return Movie.builder()
                .title(request.title())
                .director(request.director())
                .releaseYear(request.releaseYear())
                .genre(request.genre())
                .description(request.description())
                .build();
    }

    /** PUT: overwrite every field, including with null. */
    public void updateAll(Movie movie, MovieRequest request) {
        movie.setTitle(request.title());
        movie.setDirector(request.director());
        movie.setReleaseYear(request.releaseYear());
        movie.setGenre(request.genre());
        movie.setDescription(request.description());
    }

    /** PATCH: a missing field means "leave unchanged". */
    public void updatePartial(Movie movie, MoviePatchRequest request) {
        if (Objects.nonNull(request.title())) movie.setTitle(request.title());
        if (Objects.nonNull(request.director())) movie.setDirector(request.director());
        if (Objects.nonNull(request.releaseYear())) movie.setReleaseYear(request.releaseYear());
        if (Objects.nonNull(request.genre())) movie.setGenre(request.genre());
        if (Objects.nonNull(request.description())) movie.setDescription(request.description());
    }
}
