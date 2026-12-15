package com.workshop.movies.service;

import com.workshop.movies.dto.auth.LoginRequest;
import com.workshop.movies.dto.auth.RegisterRequest;
import com.workshop.movies.dto.auth.TokenResponse;
import com.workshop.movies.dto.user.UserResponse;
import com.workshop.movies.exception.ConflictException;
import com.workshop.movies.mapper.UserMapper;
import com.workshop.movies.model.Role;
import com.workshop.movies.model.User;
import com.workshop.movies.repository.UserRepository;
import com.workshop.movies.security.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered");
        }
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();
        User saved = userRepository.save(user);
        log.info("Registered user={} id={}", saved.getUsername(), saved.getId());
        return userMapper.toResponse(saved);
    }

    /** Same error for unknown user and wrong password, so usernames can't be probed. */
    public TokenResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
            TokenResponse token = tokenService.issue(authentication);
            log.info("Login succeeded for user={}", request.username());
            return token;
        } catch (BadCredentialsException ex) {
            log.warn("Login failed for user={}", request.username());
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public UserResponse me(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));
    }
}
