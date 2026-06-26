package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Account;
import com.mymoney.domain.model.Transaction;
import com.mymoney.domain.port.out.AccountRepository;
import com.mymoney.domain.port.out.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ManageTransactionService Unit Tests")
class ManageTransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private ManageTransactionService transactionService;

    private UUID userId;
    private UUID accountId;
    private Account account;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();

        account = new Account();
        account.setId(accountId);
        account.setUserId(userId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setCurrency("EUR");
    }

    @Test
    @DisplayName("Should create transaction successfully")
    void shouldCreateTransaction() {
        // Arrange
        Transaction savedTx = new Transaction();
        savedTx.setId(UUID.randomUUID());
        savedTx.setUserId(userId);
        savedTx.setAccountId(accountId);
        savedTx.setAmount(new BigDecimal("150.00"));

        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);

        // Act
        // Create parameter list expects native primitives, no more request dtos or entity passing
        Transaction result = transactionService.create(userId, accountId, null,
                LocalDateTime.now(), new BigDecimal("150.00"), "EUR",
                "Mercadona", null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getAmount()).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("Should throw DomainException when account does not belong to user")
    void shouldThrowWhenAccountBelongsToAnotherUser() {
        // Arrange
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> transactionService.create(userId, accountId, null,
                LocalDateTime.now(), new BigDecimal("50.00"), "EUR",
                "Test", null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Account not found");

        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete a transaction")
    void shouldDeleteTransaction() {
        // Arrange
        UUID txId = UUID.randomUUID();
        Transaction tx = new Transaction();
        tx.setId(txId);
        tx.setUserId(userId);
        tx.setAccountId(accountId);

        when(transactionRepository.findByIdAndUserId(txId, userId)).thenReturn(Optional.of(tx));

        // Act
        transactionService.delete(userId, txId);

        // Assert
        verify(transactionRepository).deleteById(txId);
    }

    @Test
    @DisplayName("Should find transaction by ID")
    void shouldFindById() {
        // Arrange
        UUID txId = UUID.randomUUID();
        Transaction tx = new Transaction();
        tx.setId(txId);
        tx.setUserId(userId);

        when(transactionRepository.findByIdAndUserId(txId, userId)).thenReturn(Optional.of(tx));

        // Act
        Transaction result = transactionService.findById(userId, txId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(txId);
    }

    @Test
    @DisplayName("Should update transaction successfully")
    void shouldUpdateTransaction() {
        // Arrange
        UUID txId = UUID.randomUUID();
        Transaction existing = new Transaction();
        existing.setId(txId);
        existing.setUserId(userId);
        existing.setAccountId(accountId);
        existing.setAmount(new BigDecimal("100.00"));

        when(transactionRepository.findByIdAndUserId(txId, userId)).thenReturn(Optional.of(existing));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Transaction updated = transactionService.update(userId, txId, accountId, null,
                LocalDateTime.now(), new BigDecimal("200.00"), "EUR", "New description", null);

        // Assert
        assertThat(updated.getAmount()).isEqualByComparingTo("200.00");
        assertThat(updated.getDescription()).isEqualTo("New description");
        verify(transactionRepository).save(any(Transaction.class));
    }
}
