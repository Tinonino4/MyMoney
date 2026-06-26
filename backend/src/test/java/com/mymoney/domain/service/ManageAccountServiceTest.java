package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Account;
import com.mymoney.domain.port.out.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ManageAccountService Unit Tests")
class ManageAccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private ManageAccountService accountService;

    private UUID userId;
    private UUID accountId;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        testAccount = Account.create(userId, "Checking", "checking", "EUR");
        testAccount.setId(accountId);
    }

    @Test
    @DisplayName("Should create account successfully")
    void shouldCreateAccount() {
        // Arrange
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Account result = accountService.create(userId, "Savings", "savings", "USD", new BigDecimal("100.00"));

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getName()).isEqualTo("Savings");
        assertThat(result.getCurrency()).isEqualTo("USD");
        assertThat(result.getBalance()).isEqualByComparingTo("100.00");
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("Should find active accounts by user")
    void shouldFindActiveByUser() {
        // Arrange
        when(accountRepository.findActiveByUserId(userId)).thenReturn(List.of(testAccount));

        // Act
        List<Account> results = accountService.findActiveByUser(userId);

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(accountId);
    }

    @Test
    @DisplayName("Should find account by ID and user")
    void shouldFindById() {
        // Arrange
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(testAccount));

        // Act
        Account result = accountService.findById(userId, accountId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(accountId);
    }

    @Test
    @DisplayName("Should throw DomainException when account not found")
    void shouldThrowWhenNotFound() {
        // Arrange
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> accountService.findById(userId, accountId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Account not found");
    }

    @Test
    @DisplayName("Should deactivate account")
    void shouldDeactivateAccount() {
        // Arrange
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        accountService.deactivate(userId, accountId);

        // Assert
        assertThat(testAccount.getIsActive()).isFalse();
        verify(accountRepository).save(testAccount);
    }
}
