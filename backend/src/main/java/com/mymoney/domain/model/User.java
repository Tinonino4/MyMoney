package com.mymoney.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * User domain model — POJO puro, sin anotaciones JPA ni Spring.
 *
 * Contiene únicamente la información que el dominio necesita conocer.
 * La lógica de UserDetails de Spring Security vive en infrastructure/security/.
 */
@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private UUID id;
    private String email;
    private String passwordHash;
    private Role role;
    private boolean enabled;
    private boolean accountNonExpired;
    private boolean accountNonLocked;
    private boolean credentialsNonExpired;
    private String baseCurrency;
    private String timezone;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Factory para crear un nuevo usuario con valores por defecto.
     */
    public static User create(String email, String passwordHash, Role role) {
        Instant now = Instant.now();
        return User.builder()
                .id(UUID.randomUUID())
                .email(email)
                .passwordHash(passwordHash)
                .role(role)
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .baseCurrency("EUR")
                .timezone("Europe/Madrid")
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}
