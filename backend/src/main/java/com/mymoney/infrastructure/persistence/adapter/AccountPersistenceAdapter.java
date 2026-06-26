package com.mymoney.infrastructure.persistence.adapter;

import com.mymoney.domain.model.Account;
import com.mymoney.domain.port.out.AccountRepository;
import com.mymoney.infrastructure.persistence.entity.AccountEntity;
import com.mymoney.infrastructure.persistence.entity.UserEntity;
import com.mymoney.infrastructure.persistence.repository.JpaAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountRepository {

    private final JpaAccountRepository jpaRepository;

    @Override
    public Account save(Account account) {
        AccountEntity entity = toEntity(account);
        AccountEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Account> findByIdAndUserId(UUID id, UUID userId) {
        return jpaRepository.findByIdAndUserId(id, userId).map(this::toDomain);
    }

    @Override
    public List<Account> findActiveByUserId(UUID userId) {
        return jpaRepository.findByUserIdAndIsActiveTrue(userId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    // --- Mapeos Privados ---

    private Account toDomain(AccountEntity entity) {
        if (entity == null) return null;
        UUID userId = null;
        if (entity.getUser() != null) {
            userId = entity.getUser().getId();
        }
        
        return Account.builder()
                .id(entity.getId())
                .userId(userId)
                .name(entity.getName())
                .type(entity.getType())
                .currency(entity.getCurrency())
                .balance(entity.getBalance())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private AccountEntity toEntity(Account domain) {
        if (domain == null) return null;
        
        // El adaptador crea una "proxy" UserEntity solo con el ID necesario 
        // para mantener la relación de foreign key en JPA, sin consultar BDD.
        UserEntity userRef = new UserEntity();
        userRef.setId(domain.getUserId());
        
        return AccountEntity.builder()
                .id(domain.getId())
                .user(userRef)
                .name(domain.getName())
                .type(domain.getType())
                .currency(domain.getCurrency())
                .balance(domain.getBalance())
                .isActive(domain.getIsActive())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
