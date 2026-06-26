package com.mymoney.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank(message = "Account name is required")
        String name,

        @NotBlank(message = "Account type is required")
        String type,

        @NotBlank(message = "Currency is required")
        String currency,

        BigDecimal initialBalance
) {}
