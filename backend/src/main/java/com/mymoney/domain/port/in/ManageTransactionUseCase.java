package com.mymoney.domain.port.in;

import com.mymoney.domain.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Driving port — Use Case para gestión de transacciones financieras.
 *
 * Trabaja con objetos de dominio (Transaction), no con DTOs.
 * El mapeo DTO ↔ dominio ocurre en el controller (driving adapter).
 */
public interface ManageTransactionUseCase {

    Transaction create(UUID userId, UUID accountId, UUID categoryId,
                       LocalDateTime date, BigDecimal amount, String currency,
                       String description, String notes);

    Page<Transaction> findByUser(UUID userId, Pageable pageable);

    Page<Transaction> findByUserAndDateRange(UUID userId, LocalDateTime from,
                                             LocalDateTime to, Pageable pageable);

    Page<Transaction> search(UUID userId, String keyword, Pageable pageable);

    Transaction findById(UUID userId, UUID transactionId);

    Transaction update(UUID userId, UUID transactionId, UUID accountId, UUID categoryId,
                       LocalDateTime date, BigDecimal amount, String currency,
                       String description, String notes);

    void delete(UUID userId, UUID transactionId);
}
