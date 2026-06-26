package com.mymoney.domain.port.in;

import com.mymoney.domain.model.Account;

import java.util.List;
import java.util.UUID;

/**
 * Driving port — Use Case para gestión de cuentas bancarias.
 * Los controllers llaman a esta interfaz; el domain service la implementa.
 */
public interface ManageAccountUseCase {

    Account create(UUID userId, String name, String type, String currency, java.math.BigDecimal initialBalance);

    List<Account> findActiveByUser(UUID userId);

    Account findById(UUID userId, UUID accountId);

    Account deactivate(UUID userId, UUID accountId);
}
