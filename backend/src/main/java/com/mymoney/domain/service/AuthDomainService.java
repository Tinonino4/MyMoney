package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Role;
import com.mymoney.domain.model.User;
import com.mymoney.domain.port.in.AuthUseCase;
import com.mymoney.domain.port.out.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;
import java.util.function.Function;

/**
 * Domain service — autenticación de usuarios.
 * SIN @Service: se registra como @Bean en ApplicationConfig.
 *
 * Nota: La verificación de password (BCrypt) se delega a una función
 * inyectada como puerto funcional, para que el dominio no dependa de
 * PasswordEncoder de Spring Security.
 */
@RequiredArgsConstructor
public class AuthDomainService implements AuthUseCase {

    private final UserRepository userRepository;

    /**
     * Función que encripta un password raw → hash.
     * Inyectada desde ApplicationConfig (usando PasswordEncoder de infraestructura).
     */
    private final Function<String, String> passwordEncoder;

    /**
     * Función que verifica raw password contra el hash almacenado.
     */
    private final java.util.function.BiFunction<String, String, Boolean> passwordMatcher;

    @Override
    public User register(String email, String rawPassword, String baseCurrency, String timezone) {
        if (userRepository.existsByEmail(email)) {
            throw new DomainException("EMAIL_ALREADY_EXISTS",
                    "El email ya está registrado: " + email);
        }

        String hash = passwordEncoder.apply(rawPassword);
        User user = User.create(email, hash, Role.USER);

        if (baseCurrency != null) user.setBaseCurrency(baseCurrency);
        if (timezone != null)     user.setTimezone(timezone);

        return userRepository.save(user);
    }

    @Override
    public User login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new DomainException("INVALID_CREDENTIALS",
                        "Email o contraseña incorrectos"));

        if (!passwordMatcher.apply(rawPassword, user.getPasswordHash())) {
            throw new DomainException("INVALID_CREDENTIALS",
                    "Email o contraseña incorrectos");
        }

        return user;
    }

    @Override
    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new DomainException("USER_NOT_FOUND",
                        "User not found: " + userId));
    }
}
