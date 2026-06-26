package com.mymoney.infrastructure.persistence.repository;

import com.mymoney.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaAccountRepository extends JpaRepository<AccountEntity, UUID> {
    
    List<AccountEntity> findByUserId(UUID userId);
    
    List<AccountEntity> findByUserIdAndIsActiveTrue(UUID userId);
    
    Optional<AccountEntity> findByIdAndUserId(UUID id, UUID userId);
}
