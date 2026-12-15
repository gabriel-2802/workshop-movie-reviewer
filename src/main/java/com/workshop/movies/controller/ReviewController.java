package com.workshop.movies.controller;

import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getAll(@RequestParam(required = false) Long movieId,
                                                       @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(reviewService.findAll(movieId, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getById(@PathVariable Long id) {
        return reviewService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> create(@RequestBody ReviewRequest request) {
        if (!isValid(request)) {
            return ResponseEntity.badRequest().build();
        }
        return reviewService.create(request)
                .map(created -> {
                    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                            .path("/{id}").buildAndExpand(created.id()).toUri();
                    return ResponseEntity.created(location).body(created);
                })
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> replace(@PathVariable Long id, @RequestBody ReviewUpdateRequest request) {
        if (!isValid(request)) {
            return ResponseEntity.badRequest().build();
        }
        return reviewService.replace(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ReviewResponse> update(@PathVariable Long id, @RequestBody ReviewUpdateRequest request) {
        if (Objects.nonNull(request.grade()) && !isGradeInRange(request.grade())) {
            return ResponseEntity.badRequest().build();
        }
        return reviewService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return reviewService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private boolean isGradeInRange(Integer grade) {
        return grade >= 1 && grade <= 10;
    }

    private boolean isValid(ReviewRequest request) {
        return Objects.nonNull(request)
                && Objects.nonNull(request.movieId())
                && Objects.nonNull(request.userId())
                && Objects.nonNull(request.grade())
                && isGradeInRange(request.grade());
    }

    private boolean isValid(ReviewUpdateRequest request) {
        return Objects.nonNull(request)
                && Objects.nonNull(request.grade())
                && isGradeInRange(request.grade());
    }
}
