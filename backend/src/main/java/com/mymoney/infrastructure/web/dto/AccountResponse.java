package com.mymoney.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String name,
        String type,
        String currency,
        BigDecimal balance,
        Boolean isActive
) {}
