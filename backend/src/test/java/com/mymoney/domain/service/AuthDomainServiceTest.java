package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Role;
import com.mymoney.domain.model.User;
import com.mymoney.domain.port.out.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthDomainService Unit Tests")
class AuthDomainServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private Function<String, String> passwordEncoder;

    @Mock
    private BiFunction<String, String, Boolean> passwordMatcher;

    @InjectMocks
    private AuthDomainService authDomainService;

    private User testUser;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testUser = User.create("tino@mymoney.com", "hashed_password", Role.USER);
        testUser.setId(testUserId);
    }

    @Test
    @DisplayName("Should register new user successfully")
    void shouldRegisterUserSuccessfully() {
        // Arrange
        when(userRepository.existsByEmail("new@email.com")).thenReturn(false);
        when(passwordEncoder.apply("raw_password")).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = authDomainService.register("new@email.com", "raw_password", "EUR", "UTC");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("new@email.com");
        assertThat(result.getPasswordHash()).isEqualTo("hashed_password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw DomainException when registering existing email")
    void shouldThrowWhenEmailExists() {
        // Arrange
        when(userRepository.existsByEmail("tino@mymoney.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authDomainService.register("tino@mymoney.com", "password", "EUR", "UTC"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("El email ya está registrado");
    }

    @Test
    @DisplayName("Should login successfully with correct credentials")
    void shouldLoginSuccessfully() {
        // Arrange
        when(userRepository.findByEmail("tino@mymoney.com")).thenReturn(Optional.of(testUser));
        when(passwordMatcher.apply("raw_password", "hashed_password")).thenReturn(true);

        // Act
        User result = authDomainService.login("tino@mymoney.com", "raw_password");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testUserId);
    }

    @Test
    @DisplayName("Should throw DomainException with wrong password")
    void shouldThrowWithWrongPassword() {
        // Arrange
        when(userRepository.findByEmail("tino@mymoney.com")).thenReturn(Optional.of(testUser));
        when(passwordMatcher.apply("wrong", "hashed_password")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authDomainService.login("tino@mymoney.com", "wrong"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Email o contraseña incorrectos");
    }

    @Test
    @DisplayName("Should throw DomainException when user not found by ID")
    void shouldThrowWhenUserNotFoundById() {
        // Arrange
        UUID unknownId = UUID.randomUUID();
        when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authDomainService.findById(unknownId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Should find user by ID successfully")
    void shouldFindUserByIdSuccessfully() {
        // Arrange
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        // Act
        User result = authDomainService.findById(testUserId);

        // Assert
        assertThat(result.getId()).isEqualTo(testUserId);
        assertThat(result.getEmail()).isEqualTo("tino@mymoney.com");
    }
}
