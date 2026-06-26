package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Transaction;
import com.mymoney.domain.port.in.ManageTransactionUseCase;
import com.mymoney.domain.port.out.AccountRepository;
import com.mymoney.domain.port.out.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain service — gestión de transacciones financieras.
 * SIN @Service: se registra como @Bean en ApplicationConfig.
 */
@RequiredArgsConstructor
public class ManageTransactionService implements ManageTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Override
    public Transaction create(UUID userId, UUID accountId, UUID categoryId,
                              LocalDateTime date, BigDecimal amount, String currency,
                              String description, String notes) {
        // Verificar que la cuenta existe y pertenece al usuario
        accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new DomainException("ACCOUNT_NOT_FOUND",
                        "Account not found: " + accountId));

        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .accountId(accountId)
                .categoryId(categoryId)
                .date(date)
                .amount(amount)
                .currency(currency)
                .description(description)
                .notes(notes)
                .createdAt(LocalDateTime.now())
                .build();

        return transactionRepository.save(transaction);
    }

    @Override
    public Page<Transaction> findByUser(UUID userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable);
    }

    @Override
    public Page<Transaction> findByUserAndDateRange(UUID userId, LocalDateTime from,
                                                    LocalDateTime to, Pageable pageable) {
        return transactionRepository.findByUserIdAndDateRange(userId, from, to, pageable);
    }

    @Override
    public Page<Transaction> search(UUID userId, String keyword, Pageable pageable) {
        return transactionRepository.searchByUserId(userId, keyword, pageable);
    }

    @Override
    public Transaction findById(UUID userId, UUID transactionId) {
        return transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new DomainException("TRANSACTION_NOT_FOUND",
                        "Transaction not found: " + transactionId));
    }

    @Override
    public Transaction update(UUID userId, UUID transactionId, UUID accountId, UUID categoryId,
                              LocalDateTime date, BigDecimal amount, String currency,
                              String description, String notes) {
        Transaction existing = findById(userId, transactionId);

        // Verificar la nueva cuenta si cambió
        if (!existing.getAccountId().equals(accountId)) {
            accountRepository.findByIdAndUserId(accountId, userId)
                    .orElseThrow(() -> new DomainException("ACCOUNT_NOT_FOUND",
                            "Account not found: " + accountId));
        }

        existing.setAccountId(accountId);
        existing.setCategoryId(categoryId);
        existing.setDate(date);
        existing.setAmount(amount);
        existing.setCurrency(currency);
        existing.setDescription(description);
        existing.setNotes(notes);

        return transactionRepository.save(existing);
    }

    @Override
    public void delete(UUID userId, UUID transactionId) {
        Transaction transaction = findById(userId, transactionId);
        transactionRepository.deleteById(transaction.getId());
    }
}
