package com.mymoney.domain.model;

import lombok.*;

import java.util.UUID;

/**
 * Category domain model — POJO puro, sin anotaciones JPA ni Spring.
 *
 * userId null → categoría global del sistema.
 * parentId null → categoría raíz (sin padre).
 */
@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    private UUID id;
    private UUID userId;    // null = categoría global del sistema
    private UUID parentId;  // null = categoría raíz
    private String name;
    private String type;    // income, expense, transfer
    private String colorHex;
    private String icon;

    /**
     * Comprueba si esta categoría pertenece al usuario especificado o es global.
     */
    public boolean isAccessibleByUser(UUID userId) {
        return this.userId == null || this.userId.equals(userId);
    }

    /**
     * Comprueba si esta categoría es editable por el usuario (propia o global).
     */
    public boolean isEditableByUser(UUID userId) {
        return this.userId == null || this.userId.equals(userId);
    }

    /**
     * Comprueba si esta es una categoría del sistema (sin propietario).
     */
    public boolean isSystemCategory() {
        return this.userId == null;
    }
}
