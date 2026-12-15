package com.workshop.movies.service;

import com.workshop.movies.dto.review.ReviewPatchRequest;
import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.model.Movie;
import com.workshop.movies.model.Review;
import com.workshop.movies.model.User;
import com.workshop.movies.repository.MovieRepository;
import com.workshop.movies.repository.ReviewRepository;
import com.workshop.movies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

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

    public Optional<ReviewResponse> findById(Long id) {
        return reviewRepository.findById(id).map(reviewMapper::toResponse);
    }

    /** Empty if the movie or the user doesn't exist. */
    @Transactional
    public Optional<ReviewResponse> create(ReviewRequest request) {
        Optional<Movie> movie = movieRepository.findById(request.movieId());
        Optional<User> user = userRepository.findById(request.userId());
        if (movie.isEmpty() || user.isEmpty()) {
            return Optional.empty();
        }
        Review saved = reviewRepository.save(reviewMapper.toEntity(request, movie.get(), user.get()));
        log.debug("Created review {}", saved.getId());
        return Optional.of(reviewMapper.toResponse(saved));
    }

    @Transactional
    public Optional<ReviewResponse> replace(Long id, ReviewUpdateRequest request) {
        return reviewRepository.findById(id).map(review -> {
            reviewMapper.updateAll(review, request);
            return reviewMapper.toResponse(reviewRepository.save(review));
        });
    }

    @Transactional
    public Optional<ReviewResponse> update(Long id, ReviewPatchRequest request) {
        return reviewRepository.findById(id).map(review -> {
            reviewMapper.updatePartial(review, request);
            return reviewMapper.toResponse(reviewRepository.save(review));
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            return false;
        }
        reviewRepository.deleteById(id);
        return true;
    }
}
