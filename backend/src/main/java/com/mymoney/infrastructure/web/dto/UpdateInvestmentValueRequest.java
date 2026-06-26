package com.mymoney.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record UpdateInvestmentValueRequest(
        @NotNull(message = "New value is required") @PositiveOrZero BigDecimal newValue
) {}
