package com.mymoney.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID accountId,
        String accountName,
        UUID categoryId,
        String categoryName,
        String categoryIcon,
        String categoryType,
        UUID parentCategoryId,
        String parentCategoryName,
        String parentCategoryIcon,
        BigDecimal amount,
        String currency,
        LocalDateTime date,
        String description,
        String notes,
        LocalDateTime createdAt
) {}
