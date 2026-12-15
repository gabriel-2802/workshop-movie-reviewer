package com.workshop.movies.repository;

import com.workshop.movies.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByMovieId(Long movieId);           // property path: review.movie.id

    List<Review> findByUserId(Long userId);

    /** Derived query across the relation: review.user.username. */
    boolean existsByIdAndUserUsername(Long id, String username);

    List<Review> findByMovieIdAndUserId(Long movieId, Long userId);

    /** JPQL uses entity and field names, not table and column names. Null when there are no reviews. */
    @Query("select avg(r.grade) from Review r where r.movie.id = :movieId")
    Double findAverageGradeByMovieId(@Param("movieId") Long movieId);
}
