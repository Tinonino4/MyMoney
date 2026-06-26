package com.mymoney.infrastructure.security;

import org.springframework.security.core.Authentication;

import java.util.UUID;

/**
 * Representa el usuario autenticado extraído del JWT.
 */
public record JwtUserPrincipal(UUID userId, String email) {

    /**
     * Extrae el JwtUserPrincipal desde el objeto Authentication de Spring Security.
     */
    public static JwtUserPrincipal fromAuthentication(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof JwtUserPrincipal principal) {
            return principal;
        }
        throw new IllegalStateException("Authentication no contiene un JwtUserPrincipal válido");
    }
}
