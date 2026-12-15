package com.workshop.movies.dto.user;

import com.workshop.movies.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** PATCH: every field is optional, but whatever is sent must be valid. */
public record UserPatchRequest(
        @Size(min = 3, max = 50) String username,
        @Email @Size(min = 1, max = 254) String email,
        @Size(min = 8, max = 100) String password,
        Role role) {
}
