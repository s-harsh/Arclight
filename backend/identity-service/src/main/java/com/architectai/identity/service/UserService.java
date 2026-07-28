package com.architectai.identity.service;

import com.architectai.identity.dto.AuthResponse;
import com.architectai.identity.dto.LoginRequest;
import com.architectai.identity.dto.RegisterRequest;
import com.architectai.identity.dto.UserProfileResponse;
import com.architectai.identity.exception.EmailAlreadyRegisteredException;
import com.architectai.identity.exception.InvalidCredentialsException;
import com.architectai.identity.model.User;
import com.architectai.identity.repository.UserRepository;
import com.architectai.identity.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyRegisteredException(request.email());
        }
        User user = new User(
                UUID.randomUUID(),
                request.email(),
                request.name(),
                passwordEncoder.encode(request.password()),
                Instant.now()
        );
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return new AuthResponse(jwtService.issueToken(user.getId(), user.getEmail()));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(InvalidCredentialsException::new);
        return new UserProfileResponse(user.getId(), user.getEmail(), user.getName());
    }
}
