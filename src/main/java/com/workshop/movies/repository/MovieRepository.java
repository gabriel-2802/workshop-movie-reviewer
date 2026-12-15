package com.workshop.movies.repository;

import com.workshop.movies.model.Movie;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class MovieRepository {
    private final Map<Long, Movie> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    public List<Movie> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Movie> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public Movie save(Movie movie) {
        if (Objects.isNull(movie.getId())) {
            movie.setId(idSequence.incrementAndGet());
        }
        store.put(movie.getId(), movie);
        return movie;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
