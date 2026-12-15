package com.workshop.movies.service;

import com.workshop.movies.dto.review.ReviewResponse;
import com.workshop.movies.dto.user.UserPatchRequest;
import com.workshop.movies.dto.user.UserRequest;
import com.workshop.movies.dto.user.UserResponse;
import com.workshop.movies.mapper.ReviewMapper;
import com.workshop.movies.mapper.UserMapper;
import com.workshop.movies.model.User;
import com.workshop.movies.repository.ReviewRepository;
import com.workshop.movies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    public Optional<UserResponse> findById(Long id) {
        return userRepository.findById(id).map(userMapper::toResponse);
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        User user = userMapper.toEntity(request);
        User saved = userRepository.save(user);
        log.debug("Created user {}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Transactional
    public Optional<UserResponse> replace(Long id, UserRequest request) {
        return userRepository.findById(id).map(user -> {
            userMapper.updateAll(user, request);
            return userMapper.toResponse(userRepository.save(user));
        });
    }

    @Transactional
    public Optional<UserResponse> update(Long id, UserPatchRequest request) {
        return userRepository.findById(id).map(user -> {
            userMapper.updatePartial(user, request);
            return userMapper.toResponse(userRepository.save(user));
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        log.debug("Deleted user {} and their reviews", id);
        return true;
    }

    public Optional<List<ReviewResponse>> findReviews(Long id) {
        if (!userRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(reviewRepository.findByUserId(id).stream().map(reviewMapper::toResponse).toList());
    }
}
