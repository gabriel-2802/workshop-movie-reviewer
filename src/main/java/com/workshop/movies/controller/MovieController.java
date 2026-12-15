package com.workshop.movies.controller;

import com.workshop.movies.dto.movie.AverageGradeResponse;
import com.workshop.movies.dto.movie.MovieRequest;
import com.workshop.movies.dto.movie.MovieResponse;
import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.service.MovieService;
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
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {
    private final MovieService movieService;

    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAll(@RequestParam(required = false) String title) {
        return ResponseEntity.ok(movieService.findAll(title));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getById(@PathVariable Long id) {
        return movieService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@RequestBody MovieRequest request) {
        if (!isValid(request)) {
            return ResponseEntity.badRequest().build();
        }
        MovieResponse created = movieService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> replace(@PathVariable Long id, @RequestBody MovieRequest request) {
        if (!isValid(request)) {
            return ResponseEntity.badRequest().build();
        }
        return movieService.replace(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponse> update(@PathVariable Long id, @RequestBody MovieRequest request) {
        return movieService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return movieService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long id) {
        return movieService.findReviews(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/average-grade")
    public ResponseEntity<AverageGradeResponse> getAverageGrade(@PathVariable Long id) {
        if (!movieService.exists(id)) {
            return ResponseEntity.notFound().build();
        }
        Double average = movieService.averageGrade(id).orElse(null);
        return ResponseEntity.ok(new AverageGradeResponse(id, average));
    }

    private boolean isValid(MovieRequest request) {
        return Objects.nonNull(request) && Objects.nonNull(request.title());
    }
}
