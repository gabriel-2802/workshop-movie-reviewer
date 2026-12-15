package com.workshop.movies.service;

import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.model.Review;
import com.workshop.movies.repository.MovieRepository;
import com.workshop.movies.repository.ReviewRepository;
import com.workshop.movies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    public List<ReviewResponse> findAll(Long movieId, Long userId) {
        return reviewRepository.findAll().stream()
                .filter(r -> Objects.isNull(movieId) || Objects.equals(r.getMovieId(), movieId))
                .filter(r -> Objects.isNull(userId) || Objects.equals(r.getUserId(), userId))
                .map(reviewMapper::toResponse)
                .toList();
    }

    public Optional<ReviewResponse> findById(Long id) {
        return reviewRepository.findById(id).map(reviewMapper::toResponse);
    }

    /** Empty if the movie or the user doesn't exist. */
    public Optional<ReviewResponse> create(ReviewRequest request) {
        if (!movieRepository.existsById(request.movieId()) || !userRepository.existsById(request.userId())) {
            return Optional.empty();
        }
        Review review = reviewMapper.toModel(request);
        review.setCreatedAt(LocalDateTime.now());
        Review saved = reviewRepository.save(review);
        log.debug("Created review {}", saved.getId());
        return Optional.of(reviewMapper.toResponse(saved));
    }

    public Optional<ReviewResponse> replace(Long id, ReviewUpdateRequest request) {
        return reviewRepository.findById(id).map(review -> {
            reviewMapper.updateAll(review, request);
            return reviewMapper.toResponse(reviewRepository.save(review));
        });
    }

    public Optional<ReviewResponse> update(Long id, ReviewUpdateRequest request) {
        return reviewRepository.findById(id).map(review -> {
            reviewMapper.updatePartial(review, request);
            return reviewMapper.toResponse(reviewRepository.save(review));
        });
    }

    public boolean delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            return false;
        }
        reviewRepository.deleteById(id);
        return true;
    }
}
