package com.workshop.movies.mapper;

import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.model.Review;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getMovieId(), review.getUserId(),
                review.getGrade(), review.getComment(), review.getCreatedAt());
    }

    public Review toModel(ReviewRequest request) {
        return Review.builder()
                .movieId(request.movieId())
                .userId(request.userId())
                .grade(request.grade())
                .comment(request.comment())
                .build();
    }

    public void updateAll(Review review, ReviewUpdateRequest request) {
        review.setGrade(request.grade());
        review.setComment(request.comment());
    }

    public void updatePartial(Review review, ReviewUpdateRequest request) {
        if (Objects.nonNull(request.grade())) review.setGrade(request.grade());
        if (Objects.nonNull(request.comment())) review.setComment(request.comment());
    }
}
