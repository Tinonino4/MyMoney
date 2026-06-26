package com.mymoney.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Account domain model — POJO puro, sin anotaciones JPA ni Spring.
 *
 * Referencia al usuario por su ID, no por la entidad JPA completa.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    private UUID id;
    private UUID userId;   // ID del propietario, no la entidad User
    private String name;
    private String type;   // checking, savings, investment
    private String currency;

    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime createdAt;

    /**
     * Factory para crear una nueva cuenta activa con saldo cero.
     */
    public static Account create(UUID userId, String name, String type, String currency) {
        return Account.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .name(name)
                .type(type)
                .currency(currency)
                .balance(BigDecimal.ZERO)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public void deactivate() {
        this.isActive = false;
    }
}
