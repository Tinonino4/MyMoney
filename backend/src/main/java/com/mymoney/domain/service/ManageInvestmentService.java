package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Investment;
import com.mymoney.domain.port.in.ManageInvestmentUseCase;
import com.mymoney.domain.port.out.InvestmentRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ManageInvestmentService implements ManageInvestmentUseCase {

    private final InvestmentRepository investmentRepository;

    public ManageInvestmentService(InvestmentRepository investmentRepository) {
        this.investmentRepository = investmentRepository;
    }

    @Override
    public Investment create(Investment investment) {
        if (investment.getInvestedAmount() == null) {
            investment.setInvestedAmount(BigDecimal.ZERO);
        }
        if (investment.getCurrentValue() == null) {
            investment.setCurrentValue(investment.getInvestedAmount());
        }
        investment.setCreatedAt(LocalDateTime.now());
        investment.setUpdatedAt(LocalDateTime.now());
        return investmentRepository.save(investment);
    }

    @Override
    public Investment updateValue(UUID id, UUID userId, BigDecimal newValue) {
        if (newValue == null || newValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException("INVALID_AMOUNT", "New value must be zero or positive");
        }
        Investment investment = findById(id, userId);
        investment.setCurrentValue(newValue);
        investment.setUpdatedAt(LocalDateTime.now());
        return investmentRepository.save(investment);
    }

    @Override
    public Investment addFunds(UUID id, UUID userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("INVALID_AMOUNT", "Amount to add must be positive");
        }
        Investment investment = findById(id, userId);
        investment.setInvestedAmount(investment.getInvestedAmount().add(amount));
        investment.setCurrentValue(investment.getCurrentValue().add(amount));
        investment.setUpdatedAt(LocalDateTime.now());
        return investmentRepository.save(investment);
    }

    @Override
    public Investment withdrawFunds(UUID id, UUID userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("INVALID_AMOUNT", "Withdrawal amount must be positive");
        }
        
        Investment investment = findById(id, userId);
        
        if (amount.compareTo(investment.getCurrentValue()) > 0) {
            throw new DomainException("INVALID_AMOUNT", "Withdrawal amount exceeds current value");
        }

        BigDecimal currentValue = investment.getCurrentValue();
        BigDecimal investedAmount = investment.getInvestedAmount();

        if (currentValue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal ratio = amount.divide(currentValue, 10, RoundingMode.HALF_UP);
            BigDecimal reduction = investedAmount.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
            investment.setInvestedAmount(investedAmount.subtract(reduction));
        }

        investment.setCurrentValue(currentValue.subtract(amount));
        investment.setUpdatedAt(LocalDateTime.now());

        return investmentRepository.save(investment);
    }

    @Override
    public List<Investment> findByUser(UUID userId) {
        return investmentRepository.findByUserId(userId);
    }

    @Override
    public Investment findById(UUID id, UUID userId) {
        return investmentRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new DomainException("INVESTMENT_NOT_FOUND", "Investment not found"));
    }

    @Override
    public void delete(UUID id, UUID userId) {
        Investment investment = findById(id, userId);
        investmentRepository.deleteById(investment.getId());
    }
}
