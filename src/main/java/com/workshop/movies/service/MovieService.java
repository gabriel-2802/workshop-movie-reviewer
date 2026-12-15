package com.workshop.movies.service;

import com.workshop.movies.dto.movie.AverageGradeResponse;
import com.workshop.movies.dto.movie.MoviePatchRequest;
import com.workshop.movies.dto.movie.MovieRequest;
import com.workshop.movies.dto.movie.MovieResponse;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.exception.ResourceNotFoundException;
import com.workshop.movies.mapper.MovieMapper;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.model.Movie;
import com.workshop.movies.repository.MovieRepository;
import com.workshop.movies.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieService {
    private final MovieRepository movieRepository;
    private final ReviewRepository reviewRepository;
    private final MovieMapper movieMapper;
    private final ReviewMapper reviewMapper;

    public List<MovieResponse> findAll(String title) {
        log.debug("Listing movies, title filter={}", title);
        List<Movie> movies = Objects.isNull(title)
                ? movieRepository.findAll()
                : movieRepository.findByTitleContainingIgnoreCase(title);
        return movies.stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    public MovieResponse findById(Long id) {
        return movieMapper.toResponse(getMovieOrThrow(id));
    }

    @Transactional
    public MovieResponse create(MovieRequest request) {
        Movie saved = movieRepository.save(movieMapper.toEntity(request));
        log.info("Created movie id={} title={}", saved.getId(), saved.getTitle());
        return movieMapper.toResponse(saved);
    }

    @Transactional
    public MovieResponse replace(Long id, MovieRequest request) {
        Movie movie = getMovieOrThrow(id);
        movieMapper.updateAll(movie, request);
        Movie saved = movieRepository.save(movie);
        log.info("Replaced movie id={} title={}", id, saved.getTitle());
        return movieMapper.toResponse(saved);
    }

    @Transactional
    public MovieResponse update(Long id, MoviePatchRequest request) {
        Movie movie = getMovieOrThrow(id);
        movieMapper.updatePartial(movie, request);
        Movie saved = movieRepository.save(movie);
        log.info("Updated movie id={}", id);
        return movieMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        getMovieOrThrow(id);
        movieRepository.deleteById(id);
        log.info("Deleted movie id={} (cascade reviews)", id);
    }

    public List<ReviewResponse> findReviews(Long id) {
        getMovieOrThrow(id);
        return reviewRepository.findByMovieId(id).stream().map(reviewMapper::toResponse).toList();
    }

    /** averageGrade is null if the movie has no reviews. */
    public AverageGradeResponse averageGrade(Long movieId) {
        getMovieOrThrow(movieId);
        return new AverageGradeResponse(movieId, reviewRepository.findAverageGradeByMovieId(movieId));
    }

    private Movie getMovieOrThrow(Long id) {
        return movieRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Movie", id));
    }
}
