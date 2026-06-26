package com.mymoney.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Transaction domain model — POJO puro, sin anotaciones JPA ni Spring.
 *
 * Referencia a User, Account y Category únicamente por sus IDs.
 * La resolución de objetos relacionados es responsabilidad del adaptador de persistencia.
 */
@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    private UUID id;
    private UUID userId;
    private UUID accountId;
    private UUID categoryId;   // nullable
    private LocalDateTime date;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String notes;
    private String originalHash;  // para deduplicación en importaciones
    private LocalDateTime createdAt;
}
