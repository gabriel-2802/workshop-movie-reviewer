package com.workshop.movies.service;

import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.user.UserPatchRequest;
import com.workshop.movies.dto.user.UserRequest;
import com.workshop.movies.dto.user.UserResponse;
import com.workshop.movies.exception.ConflictException;
import com.workshop.movies.exception.ResourceNotFoundException;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.mapper.UserMapper;
import com.workshop.movies.model.Role;
import com.workshop.movies.model.User;
import com.workshop.movies.repository.ReviewRepository;
import com.workshop.movies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    public UserResponse findById(Long id) {
        return userMapper.toResponse(getUserOrThrow(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        requireFree(request.username(), request.email(), null);
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);
        log.info("Created user id={} username={}", saved.getId(), saved.getUsername());
        return userMapper.toResponse(saved);
    }

    @Transactional
    public UserResponse replace(Long id, UserRequest request) {
        User user = getUserOrThrow(id);
        requireFree(request.username(), request.email(), user);
        userMapper.updateAll(user, request);
        user.setPassword(passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);
        log.info("Replaced user id={}", id);
        return userMapper.toResponse(saved);
    }

    @Transactional
    public UserResponse update(Long id, UserPatchRequest request) {
        User user = getUserOrThrow(id);
        requireFree(request.username(), request.email(), user);
        Role oldRole = user.getRole();
        userMapper.updatePartial(user, request);
        if (Objects.nonNull(request.password())) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        User saved = userRepository.save(user);
        log.info("Updated user id={}", id);
        if (!Objects.equals(oldRole, saved.getRole())) {
            log.info("Changed role of user id={} to {}", id, saved.getRole());
        }
        return userMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        getUserOrThrow(id);
        userRepository.deleteById(id);
        log.info("Deleted user id={} (cascade reviews)", id);
    }

    public List<ReviewResponse> findReviews(Long id) {
        getUserOrThrow(id);
        return reviewRepository.findByUserId(id).stream().map(reviewMapper::toResponse).toList();
    }

    /** Username/email may be null (PATCH); a value unchanged for {@code current} is fine. */
    public void requireFree(String username, String email, User current) {
        if (isTaken(username, Objects.isNull(current) ? null : current.getUsername(), userRepository::existsByUsername)) {
            throw new ConflictException("Username already taken");
        }
        if (isTaken(email, Objects.isNull(current) ? null : current.getEmail(), userRepository::existsByEmail)) {
            throw new ConflictException("Email already registered");
        }
    }

    private boolean isTaken(String value, String currentValue, Predicate<String> exists) {
        return Objects.nonNull(value) && !value.equals(currentValue) && exists.test(value);
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
