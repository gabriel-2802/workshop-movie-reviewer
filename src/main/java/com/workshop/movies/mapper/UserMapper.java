package com.workshop.movies.mapper;

import com.workshop.movies.dto.user.UserPatchRequest;
import com.workshop.movies.dto.user.UserRequest;
import com.workshop.movies.dto.user.UserResponse;
import com.workshop.movies.model.User;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt());
    }

    public User toEntity(UserRequest request) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .password(request.password())
                .build();
    }

    public void updateAll(User user, UserRequest request) {
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password());
    }

    public void updatePartial(User user, UserPatchRequest request) {
        if (Objects.nonNull(request.username())) user.setUsername(request.username());
        if (Objects.nonNull(request.email())) user.setEmail(request.email());
        if (Objects.nonNull(request.password())) user.setPassword(request.password());
    }
}
