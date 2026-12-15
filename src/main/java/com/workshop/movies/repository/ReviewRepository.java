package com.workshop.movies.repository;

import com.workshop.movies.model.Review;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ReviewRepository {
    private final Map<Long, Review> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    public List<Review> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Review> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public Review save(Review review) {
        if (Objects.isNull(review.getId())) {
            review.setId(idSequence.incrementAndGet());
        }
        store.put(review.getId(), review);
        return review;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public List<Review> findByMovieId(Long movieId) {
        return store.values().stream().filter(r -> Objects.equals(r.getMovieId(), movieId)).toList();
    }

    public List<Review> findByUserId(Long userId) {
        return store.values().stream().filter(r -> Objects.equals(r.getUserId(), userId)).toList();
    }

    public void deleteByMovieId(Long movieId) {
        store.values().removeIf(r -> Objects.equals(r.getMovieId(), movieId));
    }

    public void deleteByUserId(Long userId) {
        store.values().removeIf(r -> Objects.equals(r.getUserId(), userId));
    }
}
