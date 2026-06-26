package com.mymoney.infrastructure.persistence.repository;

import com.mymoney.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaTransactionRepository extends JpaRepository<TransactionEntity, UUID> {
    
    Optional<TransactionEntity> findByIdAndUserId(UUID id, UUID userId);
    
    Page<TransactionEntity> findByUserId(UUID userId, Pageable pageable);
    
    Page<TransactionEntity> findByUserIdAndDateBetween(
            UUID userId, 
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            Pageable pageable
    );
    
    @Query(value = "SELECT * FROM transactions t WHERE t.user_id = :userId " +
                   "AND t.textsearchable_index_col @@ to_tsquery('spanish', :keyword)", 
           nativeQuery = true)
    Page<TransactionEntity> searchByKeyword(
            @Param("userId") UUID userId, 
            @Param("keyword") String keyword, 
            Pageable pageable
    );

    boolean existsByOriginalHash(String originalHash);

    long countByCategoryId(UUID categoryId);
}
