package com.mymoney.infrastructure.persistence.repository;

import com.mymoney.infrastructure.persistence.entity.InvestmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaInvestmentRepository extends JpaRepository<InvestmentEntity, UUID> {
    List<InvestmentEntity> findByUserId(UUID userId);
    Optional<InvestmentEntity> findByIdAndUserId(UUID id, UUID userId);
}
