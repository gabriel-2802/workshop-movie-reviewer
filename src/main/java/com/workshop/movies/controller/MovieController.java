package com.workshop.movies.controller;

import com.workshop.movies.dto.movie.AverageGradeResponse;
import com.workshop.movies.dto.movie.MoviePatchRequest;
import com.workshop.movies.dto.movie.MovieRequest;
import com.workshop.movies.dto.movie.MovieResponse;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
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

@Tag(name = "Movies")
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {
    private final MovieService movieService;

    @Operation(summary = "List movies, optionally filtered by title")
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAll(@RequestParam(required = false) String title) {
        return ResponseEntity.ok(movieService.findAll(title));
    }

    @Operation(summary = "Get a movie")
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.findById(id));
    }

    @Operation(summary = "Create a movie (admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Admin role required")
    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        MovieResponse created = movieService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace a movie (admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Admin role required")
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> replace(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        return ResponseEntity.ok(movieService.replace(id, request));
    }

    @Operation(summary = "Partially update a movie (admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Admin role required")
    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponse> update(@PathVariable Long id, @Valid @RequestBody MoviePatchRequest request) {
        return ResponseEntity.ok(movieService.update(id, request));
    }

    @Operation(summary = "Delete a movie and its reviews (admin)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Admin role required")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        movieService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reviews of a movie")
    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.findReviews(id));
    }

    @Operation(summary = "Average grade of a movie")
    @GetMapping("/{id}/average-grade")
    public ResponseEntity<AverageGradeResponse> getAverageGrade(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.averageGrade(id));
    }
}
