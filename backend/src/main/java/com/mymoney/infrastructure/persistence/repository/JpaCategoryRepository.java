package com.mymoney.infrastructure.persistence.repository;

import com.mymoney.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaCategoryRepository extends JpaRepository<CategoryEntity, UUID> {
    
    List<CategoryEntity> findByUserIdOrUserIdIsNull(UUID userId);
    
    @Modifying
    @Query("UPDATE TransactionEntity t SET t.category.id = :newCategoryId WHERE t.category.id = :oldCategoryId")
    void updateCategory(@Param("oldCategoryId") UUID oldCategoryId, @Param("newCategoryId") UUID newCategoryId);
}
