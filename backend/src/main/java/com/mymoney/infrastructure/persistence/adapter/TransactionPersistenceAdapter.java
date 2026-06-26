package com.mymoney.infrastructure.persistence.adapter;

import com.mymoney.domain.model.Transaction;
import com.mymoney.domain.port.out.TransactionRepository;
import com.mymoney.infrastructure.persistence.entity.AccountEntity;
import com.mymoney.infrastructure.persistence.entity.CategoryEntity;
import com.mymoney.infrastructure.persistence.entity.TransactionEntity;
import com.mymoney.infrastructure.persistence.entity.UserEntity;
import com.mymoney.infrastructure.persistence.repository.JpaTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TransactionPersistenceAdapter implements TransactionRepository {

    private final JpaTransactionRepository jpaRepository;

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity saved = jpaRepository.save(toEntity(transaction));
        return toDomain(saved);
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Transaction> findByIdAndUserId(UUID id, UUID userId) {
        return jpaRepository.findByIdAndUserId(id, userId).map(this::toDomain);
    }

    @Override
    public Page<Transaction> findByUserId(UUID userId, Pageable pageable) {
        return jpaRepository.findByUserId(userId, pageable).map(this::toDomain);
    }

    @Override
    public Page<Transaction> findByUserIdAndDateRange(UUID userId, LocalDateTime from,
                                                      LocalDateTime to, Pageable pageable) {
        return jpaRepository.findByUserIdAndDateBetween(userId, from, to, pageable)
                .map(this::toDomain);
    }

    @Override
    public Page<Transaction> searchByUserId(UUID userId, String keyword, Pageable pageable) {
        return jpaRepository.searchByKeyword(userId, keyword, pageable)
                .map(this::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByOriginalHash(String hash) {
        return jpaRepository.existsByOriginalHash(hash);
    }

    // --- Mapeos Privados ---

    private Transaction toDomain(TransactionEntity entity) {
        if (entity == null) return null;
        
        UUID userId = entity.getUser() != null ? entity.getUser().getId() : null;
        UUID accountId = entity.getAccount() != null ? entity.getAccount().getId() : null;
        UUID categoryId = entity.getCategory() != null ? entity.getCategory().getId() : null;

        return Transaction.builder()
                .id(entity.getId())
                .userId(userId)
                .accountId(accountId)
                .categoryId(categoryId)
                .date(entity.getDate())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .description(entity.getDescription())
                .notes(entity.getNotes())
                .originalHash(entity.getOriginalHash())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private TransactionEntity toEntity(Transaction domain) {
        if (domain == null) return null;
        
        UserEntity userRef = new UserEntity();
        userRef.setId(domain.getUserId());
        
        AccountEntity accountRef = new AccountEntity();
        accountRef.setId(domain.getAccountId());
        
        CategoryEntity categoryRef = null;
        if (domain.getCategoryId() != null) {
            categoryRef = new CategoryEntity();
            categoryRef.setId(domain.getCategoryId());
        }

        return TransactionEntity.builder()
                .id(domain.getId())
                .user(userRef)
                .account(accountRef)
                .category(categoryRef)
                .date(domain.getDate())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .description(domain.getDescription())
                .notes(domain.getNotes())
                .originalHash(domain.getOriginalHash())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
