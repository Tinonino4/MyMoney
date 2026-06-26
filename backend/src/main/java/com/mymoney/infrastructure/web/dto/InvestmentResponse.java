package com.mymoney.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record InvestmentResponse(
        UUID id,
        String name,
        String platform,
        String type,
        BigDecimal investedAmount,
        BigDecimal currentValue,
        String currency,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
