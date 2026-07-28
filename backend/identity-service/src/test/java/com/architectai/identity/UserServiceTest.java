package com.architectai.identity;

import com.architectai.identity.dto.LoginRequest;
import com.architectai.identity.dto.RegisterRequest;
import com.architectai.identity.exception.EmailAlreadyRegisteredException;
import com.architectai.identity.exception.InvalidCredentialsException;
import com.architectai.identity.model.User;
import com.architectai.identity.repository.UserRepository;
import com.architectai.identity.security.JwtService;
import com.architectai.identity.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void register_throwsWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(
                new RegisterRequest("taken@example.com", "password123", "Ada")))
                .isInstanceOf(EmailAlreadyRegisteredException.class);
    }

    @Test
    void login_throwsOnWrongPassword() {
        User user = new User(UUID.randomUUID(), "ada@example.com", "Ada", "hashed", Instant.now());
        when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> userService.login(new LoginRequest("ada@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_issuesTokenOnSuccess() {
        User user = new User(UUID.randomUUID(), "ada@example.com", "Ada", "hashed", Instant.now());
        when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("correct", "hashed")).thenReturn(true);
        when(jwtService.issueToken(any(), any())).thenReturn("signed-jwt");

        var response = userService.login(new LoginRequest("ada@example.com", "correct"));

        assertThat(response.accessToken()).isEqualTo("signed-jwt");
    }
}
