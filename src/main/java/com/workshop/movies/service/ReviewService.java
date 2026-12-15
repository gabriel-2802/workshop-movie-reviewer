package com.workshop.movies.service;

import com.workshop.movies.dto.review.ReviewPatchRequest;
import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.exception.InvalidReferenceException;
import com.workshop.movies.exception.ResourceNotFoundException;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.model.Movie;
import com.workshop.movies.model.Review;
import com.workshop.movies.model.User;
import com.workshop.movies.repository.MovieRepository;
import com.workshop.movies.repository.ReviewRepository;
import com.workshop.movies.repository.UserRepository;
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
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    public List<ReviewResponse> findAll(Long movieId, Long userId) {
        List<Review> reviews;
        if (Objects.nonNull(movieId) && Objects.nonNull(userId)) {
            reviews = reviewRepository.findByMovieIdAndUserId(movieId, userId);
        } else if (Objects.nonNull(movieId)) {
            reviews = reviewRepository.findByMovieId(movieId);
        } else if (Objects.nonNull(userId)) {
            reviews = reviewRepository.findByUserId(userId);
        } else {
            reviews = reviewRepository.findAll();
        }
        return reviews.stream().map(reviewMapper::toResponse).toList();
    }

    public ReviewResponse findById(Long id) {
        return reviewMapper.toResponse(getReviewOrThrow(id));
    }

    /** The author is the authenticated user, never taken from the request body. */
    @Transactional
    public ReviewResponse create(ReviewRequest request, String username) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new InvalidReferenceException("Movie " + request.movieId() + " does not exist"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidReferenceException("User " + username + " does not exist"));
        Review saved = reviewRepository.save(reviewMapper.toEntity(request, movie, user));
        log.info("Created review id={} movie={}", saved.getId(), movie.getId());
        return reviewMapper.toResponse(saved);
    }

    @Transactional
    public ReviewResponse replace(Long id, ReviewUpdateRequest request) {
        Review review = getReviewOrThrow(id);
        reviewMapper.updateAll(review, request);
        Review saved = reviewRepository.save(review);
        log.info("Replaced review id={}", id);
        return reviewMapper.toResponse(saved);
    }

    @Transactional
    public ReviewResponse update(Long id, ReviewPatchRequest request) {
        Review review = getReviewOrThrow(id);
        reviewMapper.updatePartial(review, request);
        Review saved = reviewRepository.save(review);
        log.info("Updated review id={}", id);
        return reviewMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        getReviewOrThrow(id);
        reviewRepository.deleteById(id);
        log.info("Deleted review id={}", id);
    }

    private Review getReviewOrThrow(Long id) {
        return reviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review", id));
    }
}
