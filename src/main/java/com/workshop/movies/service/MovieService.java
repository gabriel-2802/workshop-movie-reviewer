package com.workshop.movies.service;

import com.workshop.movies.dto.movie.AverageGradeResponse;
import com.workshop.movies.dto.movie.MovieRequest;
import com.workshop.movies.dto.movie.MovieResponse;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.mapper.MovieMapper;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.model.Movie;
import com.workshop.movies.model.Review;
import com.workshop.movies.repository.MovieRepository;
import com.workshop.movies.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieService {
    private final MovieRepository movieRepository;
    private final ReviewRepository reviewRepository;
    private final MovieMapper movieMapper;
    private final ReviewMapper reviewMapper;

    public List<MovieResponse> findAll(String title) {
        log.debug("Listing movies, title filter={}", title);
        String needle = Objects.isNull(title) ? null : title.toLowerCase();
        return movieRepository.findAll().stream()
                .filter(m -> Objects.isNull(needle)
                        || (Objects.nonNull(m.getTitle()) && m.getTitle().toLowerCase().contains(needle)))
                .map(movieMapper::toResponse)
                .toList();
    }

    public Optional<MovieResponse> findById(Long id) {
        return movieRepository.findById(id).map(movieMapper::toResponse);
    }

    public MovieResponse create(MovieRequest request) {
        Movie saved = movieRepository.save(movieMapper.toModel(request));
        log.debug("Created movie {}", saved.getId());
        return movieMapper.toResponse(saved);
    }

    public Optional<MovieResponse> replace(Long id, MovieRequest request) {
        return movieRepository.findById(id).map(movie -> {
            movieMapper.updateAll(movie, request);
            return movieMapper.toResponse(movieRepository.save(movie));
        });
    }

    public Optional<MovieResponse> update(Long id, MovieRequest request) {
        return movieRepository.findById(id).map(movie -> {
            movieMapper.updatePartial(movie, request);
            return movieMapper.toResponse(movieRepository.save(movie));
        });
    }

    public boolean delete(Long id) {
        if (!movieRepository.existsById(id)) {
            return false;
        }
        reviewRepository.deleteByMovieId(id);
        movieRepository.deleteById(id);
        log.debug("Deleted movie {} and its reviews", id);
        return true;
    }

    public Optional<List<ReviewResponse>> findReviews(Long id) {
        if (!movieRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(reviewRepository.findByMovieId(id).stream().map(reviewMapper::toResponse).toList());
    }

    /** Empty if the movie doesn't exist; averageGrade is null if it has no reviews. */
    public Optional<AverageGradeResponse> averageGrade(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            return Optional.empty();
        }
        Double average = reviewRepository.findByMovieId(movieId).stream()
                .map(Review::getGrade)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .stream().boxed().findFirst().orElse(null);
        return Optional.of(new AverageGradeResponse(movieId, average));
    }
}
