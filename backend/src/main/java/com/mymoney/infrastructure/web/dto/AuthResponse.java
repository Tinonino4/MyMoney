package com.mymoney.infrastructure.web.dto;

/**
 * DTO de respuesta de autenticación con token JWT.
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        String email,
        String baseCurrency) {

    public AuthResponse(String accessToken, String email, String baseCurrency) {
        this(accessToken, "Bearer", email, baseCurrency);
    }
}
