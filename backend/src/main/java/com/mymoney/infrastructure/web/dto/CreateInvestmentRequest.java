package com.mymoney.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateInvestmentRequest(
        @NotBlank(message = "Name cannot be blank") String name,
        @NotBlank(message = "Platform cannot be blank") String platform,
        @NotBlank(message = "Type cannot be blank (e.g. ROBOADVISOR, CRYPTO)") String type,
        @NotNull(message = "Initial amount is required") @PositiveOrZero BigDecimal initialAmount,
        @NotBlank(message = "Currency cannot be blank") String currency
) {}
