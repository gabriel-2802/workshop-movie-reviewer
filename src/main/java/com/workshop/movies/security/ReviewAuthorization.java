package com.workshop.movies.security;

import com.workshop.movies.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Used from @PreAuthorize: "is this my review?" */
@Component("reviewAuthorization")
@RequiredArgsConstructor
public class ReviewAuthorization {
    private final ReviewRepository reviewRepository;

    public boolean isAuthor(Long reviewId, String username) {
        return reviewRepository.existsByIdAndUserUsername(reviewId, username);
    }
}
