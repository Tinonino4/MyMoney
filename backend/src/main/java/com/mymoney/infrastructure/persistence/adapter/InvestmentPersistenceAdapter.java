package com.mymoney.infrastructure.persistence.adapter;

import com.mymoney.domain.model.Investment;
import com.mymoney.domain.port.out.InvestmentRepository;
import com.mymoney.infrastructure.persistence.entity.InvestmentEntity;
import com.mymoney.infrastructure.persistence.entity.UserEntity;
import com.mymoney.infrastructure.persistence.repository.JpaInvestmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvestmentPersistenceAdapter implements InvestmentRepository {

    private final JpaInvestmentRepository jpaInvestmentRepository;

    @Override
    public Investment save(Investment investment) {
        InvestmentEntity entity = toEntity(investment);
        InvestmentEntity saved = jpaInvestmentRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Investment> findByIdAndUserId(UUID id, UUID userId) {
        return jpaInvestmentRepository.findByIdAndUserId(id, userId)
                .map(this::toDomain);
    }

    @Override
    public List<Investment> findByUserId(UUID userId) {
        return jpaInvestmentRepository.findByUserId(userId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        jpaInvestmentRepository.deleteById(id);
    }

    private InvestmentEntity toEntity(Investment domain) {
        InvestmentEntity entity = new InvestmentEntity();
        entity.setId(domain.getId());
        
        UserEntity user = new UserEntity();
        user.setId(domain.getUserId());
        entity.setUser(user);
        
        entity.setName(domain.getName());
        entity.setPlatform(domain.getPlatform());
        entity.setType(domain.getType());
        entity.setInvestedAmount(domain.getInvestedAmount());
        entity.setCurrentValue(domain.getCurrentValue());
        entity.setCurrency(domain.getCurrency());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    private Investment toDomain(InvestmentEntity entity) {
        return Investment.builder()
                .id(entity.getId())
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .name(entity.getName())
                .platform(entity.getPlatform())
                .type(entity.getType())
                .investedAmount(entity.getInvestedAmount())
                .currentValue(entity.getCurrentValue())
                .currency(entity.getCurrency())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
