package com.mymoney.domain.port.in;

import com.mymoney.domain.model.User;

import java.util.UUID;

/**
 * Driving port — Use Case para autenticación: registro y login.
 *
 * Devuelve el User del dominio. El token JWT lo genera el driving adapter
 * (AuthController), ya que es una preocupación de infraestructura.
 */
public interface AuthUseCase {

    /**
     * Registra un nuevo usuario. Lanza excepción de dominio si el email ya existe.
     */
    User register(String email, String rawPassword, String baseCurrency, String timezone);

    /**
     * Verifica las credenciales y retorna el User autenticado.
     * Lanza excepción de dominio si son inválidas.
     */
    User login(String email, String rawPassword);

    User findById(UUID userId);
}
