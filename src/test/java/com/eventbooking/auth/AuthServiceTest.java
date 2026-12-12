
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserWhenValidDetailsAreProvided() {

        // Arrange
        String name = "Test User";
        String email = "test@gmail.com";
        String password = "password123";


        when(passwordEncoder.encode(password))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User registeredUser =
                authService.register(name, email, password);

        // Assert
        assertNotNull(registeredUser);
        assertEquals(name, registeredUser.getName());
        assertEquals(email, registeredUser.getEmail());
        assertEquals("encodedPassword", registeredUser.getPassword());
        assertEquals(Role.USER, registeredUser.getRole());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        String name = "Another User";
        String email = "test@gmail.com";
        String password = "password123";

        when(userRepository.existsByEmail(email)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(name, email, password)
        );

        verify(userRepository).existsByEmail(email);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailFormatIsInvalid() {

        // Arrange
        String name = "Test User";
        String email = "invalid-email";
        String password = "password123";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(name, email, password)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {

        // Arrange
        String name = " ";
        String email = "test@example.com";
        String password = "password123";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(name, email, password)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsBlank() {

        // Arrange
        String name = "Test User";
        String email = "test@example.com";
        String password = " ";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(name, email, password)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
    @Test
    void shouldThrowExceptionWhenPasswordIsLessThanEightCharacters() {

        // Arrange
        String name = "Test User";
        String email = "test@example.com";
        String password = "abc123";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(name, email, password)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

}
