package com.mymoney.domain.port.in;

import com.mymoney.domain.model.Investment;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ManageInvestmentUseCase {
    Investment create(Investment investment);
    Investment updateValue(UUID id, UUID userId, BigDecimal newValue);
    Investment addFunds(UUID id, UUID userId, BigDecimal amount);
    Investment withdrawFunds(UUID id, UUID userId, BigDecimal amount);
    List<Investment> findByUser(UUID userId);
    Investment findById(UUID id, UUID userId);
    void delete(UUID id, UUID userId);
}
