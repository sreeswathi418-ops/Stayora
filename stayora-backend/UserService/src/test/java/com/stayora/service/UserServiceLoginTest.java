package com.stayora.service;

import com.stayora.dto.LoginRequest;
import com.stayora.entity.Role;
import com.stayora.repository.UserRepository;
import com.stayora.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceLoginTest {
    private final UserDetailsService users = mock(UserDetailsService.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final JwtUtil jwt = mock(JwtUtil.class);
    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(userRepository, encoder, users, jwt);
    }

    @Test
    void matchingCredentialsReturnBearerToken() {
        var user = User.withUsername("user@example.com").password("encoded").roles("USER").build();
        when(users.loadUserByUsername("user@example.com")).thenReturn(user);
        when(encoder.matches("password", "encoded")).thenReturn(true);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(
                com.stayora.entity.User.builder().userId(42L).name("Test User")
                        .email("user@example.com").contact("1234567890")
                        .password("encoded").role(Role.USER).build()));
        when(jwt.generateToken(user, 42L)).thenReturn("signed-token");

        var response = service.login(new LoginRequest("user@example.com", "password"));

        assertEquals("signed-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
    }

    @Test
    void wrongPasswordDoesNotIssueToken() {
        var user = User.withUsername("user@example.com").password("encoded").roles("USER").build();
        when(users.loadUserByUsername("user@example.com")).thenReturn(user);

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("user@example.com", "wrong")));
        verifyNoInteractions(jwt);
    }

    @Test
    void unknownEmailReturnsGenericCredentialsError() {
        when(users.loadUserByUsername("missing@example.com"))
                .thenThrow(new UsernameNotFoundException("User not found"));

        var error = assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("missing@example.com", "password")));
        assertEquals("Invalid email or password", error.getMessage());
        verifyNoInteractions(jwt);
    }

    @Test
    void missingCredentialsDoNotLoadUserOrIssueToken() {
        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest(null, null)));
        verifyNoInteractions(users, jwt);
    }
}
