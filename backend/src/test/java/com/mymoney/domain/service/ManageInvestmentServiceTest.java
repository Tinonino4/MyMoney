package com.mymoney.domain.service;

import com.mymoney.domain.exception.DomainException;
import com.mymoney.domain.model.Investment;
import com.mymoney.domain.port.out.InvestmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ManageInvestmentServiceTest {

    private InvestmentRepository investmentRepository;
    private ManageInvestmentService service;

    private UUID userId;
    private UUID investmentId;

    @BeforeEach
    void setUp() {
        investmentRepository = mock(InvestmentRepository.class);
        service = new ManageInvestmentService(investmentRepository);
        userId = UUID.randomUUID();
        investmentId = UUID.randomUUID();
    }

    @Test
    void create_ShouldSetDefaultsIfAmountsAreNull() {
        Investment investment = Investment.builder().userId(userId).name("My Index").build();
        when(investmentRepository.save(any(Investment.class))).thenAnswer(i -> i.getArgument(0));

        Investment result = service.create(investment);

        assertEquals(BigDecimal.ZERO, result.getInvestedAmount());
        assertEquals(BigDecimal.ZERO, result.getCurrentValue());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
        verify(investmentRepository).save(any(Investment.class));
    }

    @Test
    void updateValue_ShouldUpdateCurrentValue() {
        Investment investment = Investment.builder().id(investmentId).userId(userId)
                .currentValue(BigDecimal.valueOf(100)).build();
        when(investmentRepository.findByIdAndUserId(investmentId, userId)).thenReturn(Optional.of(investment));
        when(investmentRepository.save(any(Investment.class))).thenAnswer(i -> i.getArgument(0));

        Investment result = service.updateValue(investmentId, userId, BigDecimal.valueOf(150));

        assertEquals(BigDecimal.valueOf(150), result.getCurrentValue());
    }

    @Test
    void addFunds_ShouldIncreaseBothInvestedAndCurrentValue() {
        Investment investment = Investment.builder().id(investmentId).userId(userId)
                .investedAmount(BigDecimal.valueOf(100))
                .currentValue(BigDecimal.valueOf(120)).build();
        when(investmentRepository.findByIdAndUserId(investmentId, userId)).thenReturn(Optional.of(investment));
        when(investmentRepository.save(any(Investment.class))).thenAnswer(i -> i.getArgument(0));

        Investment result = service.addFunds(investmentId, userId, BigDecimal.valueOf(50));

        assertEquals(BigDecimal.valueOf(150), result.getInvestedAmount());
        assertEquals(BigDecimal.valueOf(170), result.getCurrentValue());
    }

    @Test
    void withdrawFunds_ShouldReduceProportionally() {
        // Initial: invested 1000, current 1500 (50% gain)
        // Withdraw 300
        // Ratio = 300 / 1500 = 0.2
        // Invested reduction = 1000 * 0.2 = 200
        // New Invested = 800
        // New Current = 1200
        Investment investment = Investment.builder().id(investmentId).userId(userId)
                .investedAmount(new BigDecimal("1000.00"))
                .currentValue(new BigDecimal("1500.00")).build();
        when(investmentRepository.findByIdAndUserId(investmentId, userId)).thenReturn(Optional.of(investment));
        when(investmentRepository.save(any(Investment.class))).thenAnswer(i -> i.getArgument(0));

        Investment result = service.withdrawFunds(investmentId, userId, new BigDecimal("300.00"));

        assertEquals(new BigDecimal("800.00"), result.getInvestedAmount());
        assertEquals(new BigDecimal("1200.00"), result.getCurrentValue());
    }

    @Test
    void withdrawFunds_ShouldThrowIfAmountExceedsCurrentValue() {
        Investment investment = Investment.builder().id(investmentId).userId(userId)
                .investedAmount(new BigDecimal("1000.00"))
                .currentValue(new BigDecimal("1500.00")).build();
        when(investmentRepository.findByIdAndUserId(investmentId, userId)).thenReturn(Optional.of(investment));

        DomainException exception = assertThrows(DomainException.class, () ->
                service.withdrawFunds(investmentId, userId, new BigDecimal("1600.00")));
        
        assertEquals("INVALID_AMOUNT", exception.getCode());
    }
}
