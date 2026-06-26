package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Account;
import com.mymoney.domain.port.in.ManageAccountUseCase;
import com.mymoney.domain.port.out.AccountRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Domain service — implementa ManageAccountUseCase usando el puerto de salida AccountRepository.
 * SIN @Service: se registra como @Bean en ApplicationConfig.
 */
@RequiredArgsConstructor
public class ManageAccountService implements ManageAccountUseCase {

    private final AccountRepository accountRepository;

    @Override
    public Account create(UUID userId, String name, String type, String currency,
                          BigDecimal initialBalance) {
        Account account = Account.create(userId, name, type, currency);
        if (initialBalance != null) {
            account.setBalance(initialBalance);
        }
        return accountRepository.save(account);
    }

    @Override
    public List<Account> findActiveByUser(UUID userId) {
        return accountRepository.findActiveByUserId(userId);
    }

    @Override
    public Account findById(UUID userId, UUID accountId) {
        return accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new DomainException(
                        "ACCOUNT_NOT_FOUND",
                        "Account not found with id: " + accountId));
    }

    @Override
    public Account deactivate(UUID userId, UUID accountId) {
        Account account = findById(userId, accountId);
        account.deactivate();
        return accountRepository.save(account);
    }
}
