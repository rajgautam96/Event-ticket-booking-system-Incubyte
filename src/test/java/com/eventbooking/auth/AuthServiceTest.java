package com.eventbooking.auth;

import com.eventbooking.user.User;
import com.eventbooking.user.UserRepository;
import com.eventbooking.user.Role;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserWhenValidDetailsAreProvided() {
        String name = "Test User";
        String email = "test@gmail.com";
        String password = "password123";

        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registeredUser = authService.register(name, email, password);

        assertNotNull(registeredUser);
        assertEquals(name, registeredUser.getName());
        assertEquals(email, registeredUser.getEmail());
        assertEquals("encodedPassword", registeredUser.getPassword());
        assertEquals(Role.USER, registeredUser.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("test@gmail.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Another User", "test@gmail.com", "password123")
        );
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailFormatIsInvalid() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Test User", "invalid-email", "password123")
        );
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(" ", "test@example.com", "password123")
        );
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsBlank() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Test User", "test@example.com", " ")
        );
        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsLessThanEightCharacters() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Test User", "test@example.com", "abc123")
        );
        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldReturnJwtTokenWhenLoginCredentialsAreValid() {
        User user = new User();
        user.setEmail("test@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token-123");

        String token = authService.login("test@gmail.com", "password123");

        assertEquals("jwt-token-123", token);
        verify(jwtService).generateToken(user);
    }

    @Test
    void shouldThrowExceptionWhenLoginEmailIsNotFound() {
        when(userRepository.findByEmail("missing@gmail.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                authService.login("missing@gmail.com", "password123")
        );
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void shouldThrowExceptionWhenLoginPasswordDoesNotMatch() {
        User user = new User();
        user.setEmail("test@gmail.com");
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () ->
                authService.login("test@gmail.com", "wrongPassword")
        );
        verify(jwtService, never()).generateToken(any());
    }
}
