package com.workshop.movies.dto.user;

import com.workshop.movies.model.Role;

import java.time.LocalDateTime;

public record UserResponse(Long id, String username, String email, Role role, LocalDateTime createdAt) {
}
