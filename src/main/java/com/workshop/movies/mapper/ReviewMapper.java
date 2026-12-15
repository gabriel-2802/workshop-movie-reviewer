package com.workshop.movies.mapper;

import com.workshop.movies.dto.review.ReviewPatchRequest;
import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.model.Movie;
import com.workshop.movies.model.Review;
import com.workshop.movies.model.User;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getMovie().getId(), review.getUser().getId(),
                review.getGrade(), review.getComment(), review.getCreatedAt());
    }

    public Review toEntity(ReviewRequest request, Movie movie, User user) {
        return Review.builder()
                .movie(movie)
                .user(user)
                .grade(request.grade())
                .comment(request.comment())
                .build();
    }

    public void updateAll(Review review, ReviewUpdateRequest request) {
        review.setGrade(request.grade());
        review.setComment(request.comment());
    }

    public void updatePartial(Review review, ReviewPatchRequest request) {
        if (Objects.nonNull(request.grade())) review.setGrade(request.grade());
        if (Objects.nonNull(request.comment())) review.setComment(request.comment());
    }
}
