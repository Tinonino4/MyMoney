package com.mymoney.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Investment {
    private UUID id;
    private UUID userId;
    private String name;
    private String platform;
    private String type; // ROBOADVISOR, CRYPTO, INDEX_FUND, etc.
    private BigDecimal investedAmount;
    private BigDecimal currentValue;
    private String currency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
