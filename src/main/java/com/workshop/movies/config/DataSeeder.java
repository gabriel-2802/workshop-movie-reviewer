package com.workshop.movies.config;

import com.workshop.movies.model.Movie;
import com.workshop.movies.model.Review;
import com.workshop.movies.model.Role;
import com.workshop.movies.model.User;
import com.workshop.movies.repository.MovieRepository;
import com.workshop.movies.repository.ReviewRepository;
import com.workshop.movies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (movieRepository.count() > 0) {
            log.debug("Database already seeded, skipping");
            return;
        }
        Movie matrix = movie("The Matrix", "Lana and Lilly Wachowski", 1999, "Sci-Fi", "A hacker discovers reality is a simulation.");
        Movie inception = movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", "Thieves enter dreams to plant an idea.");
        Movie godfather = movie("The Godfather", "Francis Ford Coppola", 1972, "Crime", "A mafia dynasty changes hands.");
        Movie spirited = movie("Spirited Away", "Hayao Miyazaki", 2001, "Animation", "A girl works in a spirit bathhouse.");

        User alice = user("alice", "alice@example.com", "password1", Role.USER);
        User bob = user("bob", "bob@example.com", "password2", Role.USER);
        user("admin", "admin@example.com", "adminpass1", Role.ADMIN);

        review(matrix, alice, 9, "Mind-bending classic.");
        review(matrix, bob, 8, "Still holds up.");
        review(inception, alice, 9, "Great score and visuals.");
        review(godfather, bob, 10, "A masterpiece.");
        review(spirited, alice, 10, "Beautiful.");
        log.info("Seeded demo data (4 movies, 3 users, 5 reviews)");
    }

    private Movie movie(String title, String director, int year, String genre, String description) {
        return movieRepository.save(Movie.builder().title(title).director(director)
                .releaseYear(year).genre(genre).description(description).build());
    }

    private User user(String username, String email, String password, Role role) {
        return userRepository.save(User.builder().username(username).email(email)
                .password(passwordEncoder.encode(password)).role(role).build());
    }

    private void review(Movie movie, User user, int grade, String comment) {
        reviewRepository.save(Review.builder().movie(movie).user(user)
                .grade(grade).comment(comment).build());
    }
}
