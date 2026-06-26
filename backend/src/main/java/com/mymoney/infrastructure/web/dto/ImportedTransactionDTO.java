package com.mymoney.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ImportedTransactionDTO(
    String date,
    String description,
    BigDecimal amount,
    String category_name,
    String category_type,
    String fingerprint,
    String bank_name
) {}
