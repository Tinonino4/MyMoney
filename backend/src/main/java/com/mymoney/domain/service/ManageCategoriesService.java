package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Category;
import com.mymoney.domain.port.in.ManageCategoryUseCase;
import com.mymoney.domain.port.out.CategoryRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Domain service — gestión de categorías financieras.
 * SIN @Service: se registra como @Bean en ApplicationConfig.
 *
 * Contiene la lógica de negocio del delete con reasignación,
 * previamente dispersa en CategoryService (core antiguo).
 */
@RequiredArgsConstructor
public class ManageCategoriesService implements ManageCategoryUseCase {

    private final CategoryRepository categoryRepository;

    @Override
    public List<Category> findAllByUser(UUID userId) {
        return categoryRepository.findByUserIdOrSystem(userId);
    }

    @Override
    public Category create(UUID userId, UUID parentId, String name, String type,
                           String colorHex, String icon) {
        Category category = new Category();
        category.setId(UUID.randomUUID());
        category.setUserId(userId);
        category.setParentId(parentId);
        category.setName(name);
        category.setType(type);
        category.setColorHex(colorHex);
        category.setIcon(icon);
        return categoryRepository.save(category);
    }

    @Override
    public Category update(UUID userId, UUID categoryId, UUID parentId, String name,
                           String type, String colorHex, String icon) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new DomainException("CATEGORY_NOT_FOUND",
                        "Category not found with id: " + categoryId));

        if (!category.isEditableByUser(userId)) {
            throw new DomainException("CATEGORY_ACCESS_DENIED",
                    "Cannot modify a category that belongs to another user");
        }

        category.setParentId(parentId);
        category.setName(name);
        category.setType(type);
        category.setColorHex(colorHex);
        category.setIcon(icon);
        return categoryRepository.save(category);
    }

    @Override
    public void delete(UUID userId, UUID categoryId, UUID reassignToId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new DomainException("CATEGORY_NOT_FOUND",
                        "Category not found with id: " + categoryId));

        if (category.isSystemCategory() || !category.isEditableByUser(userId)) {
            throw new DomainException("CATEGORY_ACCESS_DENIED",
                    "Cannot delete this category");
        }

        long txCount = categoryRepository.countTransactionsByCategoryId(categoryId);
        if (txCount > 0) {
            if (reassignToId == null) {
                throw new DomainException("CATEGORY_IN_USE",
                        "Category has " + txCount + " transactions. Provide a reassignToId.");
            }
            Category target = categoryRepository.findById(reassignToId)
                    .orElseThrow(() -> new DomainException("CATEGORY_NOT_FOUND",
                            "Target category not found: " + reassignToId));

            if (!target.isAccessibleByUser(userId)) {
                throw new DomainException("CATEGORY_ACCESS_DENIED",
                        "Target category does not belong to user");
            }

            categoryRepository.reassignTransactions(categoryId, reassignToId);
        }

        categoryRepository.delete(categoryId);
    }

    @Override
    public long countTransactions(UUID categoryId) {
        return categoryRepository.countTransactionsByCategoryId(categoryId);
    }
}
