package com.mymoney.infrastructure.persistence.adapter;

import com.mymoney.domain.model.Category;
import com.mymoney.domain.port.out.CategoryRepository;
import com.mymoney.infrastructure.persistence.entity.CategoryEntity;
import com.mymoney.infrastructure.persistence.entity.UserEntity;
import com.mymoney.infrastructure.persistence.repository.JpaCategoryRepository;
import com.mymoney.infrastructure.persistence.repository.JpaTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CategoryPersistenceAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaCategoryRepository;
    private final JpaTransactionRepository jpaTransactionRepository;

    @Override
    public Category save(Category category) {
        CategoryEntity saved = jpaCategoryRepository.save(toEntity(category));
        return toDomain(saved);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return jpaCategoryRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Category> findByUserIdOrSystem(UUID userId) {
        return jpaCategoryRepository.findByUserIdOrUserIdIsNull(userId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(UUID id) {
        jpaCategoryRepository.deleteById(id);
    }

    @Override
    public long countTransactionsByCategoryId(UUID categoryId) {
        return jpaTransactionRepository.countByCategoryId(categoryId);
    }

    @Override
    public void reassignTransactions(UUID fromCategoryId, UUID toCategoryId) {
        jpaCategoryRepository.updateCategory(fromCategoryId, toCategoryId);
    }

    // --- Mapeos Privados ---

    private Category toDomain(CategoryEntity entity) {
        if (entity == null) return null;
        UUID userId = null;
        if (entity.getUser() != null) {
            userId = entity.getUser().getId();
        }
        
        UUID parentId = null;
        if (entity.getParent() != null) {
            parentId = entity.getParent().getId();
        }

        return Category.builder()
                .id(entity.getId())
                .userId(userId)
                .parentId(parentId)
                .name(entity.getName())
                .type(entity.getType())
                .colorHex(entity.getColorHex())
                .icon(entity.getIcon())
                .build();
    }

    private CategoryEntity toEntity(Category domain) {
        if (domain == null) return null;
        
        UserEntity userRef = null;
        if (domain.getUserId() != null) {
            userRef = new UserEntity();
            userRef.setId(domain.getUserId());
        }
        
        CategoryEntity parentRef = null;
        if (domain.getParentId() != null) {
            parentRef = new CategoryEntity();
            parentRef.setId(domain.getParentId());
        }

        return CategoryEntity.builder()
                .id(domain.getId())
                .user(userRef)
                .parent(parentRef)
                .name(domain.getName())
                .type(domain.getType())
                .colorHex(domain.getColorHex())
                .icon(domain.getIcon())
                .build();
    }
}
