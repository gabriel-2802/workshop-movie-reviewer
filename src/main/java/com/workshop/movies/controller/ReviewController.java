package com.workshop.movies.controller;

import com.workshop.movies.dto.review.ReviewPatchRequest;
import com.workshop.movies.dto.review.ReviewRequest;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.review.ReviewUpdateRequest;
import com.workshop.movies.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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

@Tag(name = "Reviews")
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private static final String OWNER_OR_ADMIN =
            "hasRole('ADMIN') or @reviewAuthorization.isAuthor(#id, authentication.name)";

    private final ReviewService reviewService;

    @Operation(summary = "List reviews, optionally by movie and/or user")
    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getAll(@RequestParam(required = false) Long movieId,
                                                       @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(reviewService.findAll(movieId, userId));
    }

    @Operation(summary = "Get a review")
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.findById(id));
    }

    @Operation(summary = "Create a review as the logged-in user")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @PostMapping
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request,
                                                 Authentication authentication) {
        ReviewResponse created = reviewService.create(request, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace a review (author or admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Not the author of this review")
    @PreAuthorize(OWNER_OR_ADMIN)
    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> replace(@PathVariable Long id, @Valid @RequestBody ReviewUpdateRequest request) {
        return ResponseEntity.ok(reviewService.replace(id, request));
    }

    @Operation(summary = "Partially update a review (author or admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Not the author of this review")
    @PreAuthorize(OWNER_OR_ADMIN)
    @PatchMapping("/{id}")
    public ResponseEntity<ReviewResponse> update(@PathVariable Long id, @Valid @RequestBody ReviewPatchRequest request) {
        return ResponseEntity.ok(reviewService.update(id, request));
    }

    @Operation(summary = "Delete a review (author or admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Not the author of this review")
    @PreAuthorize(OWNER_OR_ADMIN)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
