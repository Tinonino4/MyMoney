package com.mymoney.domain.port.in;

import com.mymoney.domain.model.Category;

import java.util.List;
import java.util.UUID;

/**
 * Driving port — Use Case para gestión de categorías.
 */
public interface ManageCategoryUseCase {

    List<Category> findAllByUser(UUID userId);

    Category create(UUID userId, UUID parentId, String name, String type,
                    String colorHex, String icon);

    Category update(UUID userId, UUID categoryId, UUID parentId, String name,
                    String type, String colorHex, String icon);

    /**
     * Elimina una categoría. Si tiene transacciones, las reasigna a reassignToId.
     *
     * @param reassignToId UUID de la categoría destino (puede ser null si no hay transacciones)
     */
    void delete(UUID userId, UUID categoryId, UUID reassignToId);

    long countTransactions(UUID categoryId);
}
