package com.mymoney.infrastructure.web.mapper;

import com.mymoney.domain.model.Investment;
import com.mymoney.infrastructure.web.dto.InvestmentResponse;
import org.springframework.stereotype.Component;

@Component
public class InvestmentMapper {

    public InvestmentResponse toResponse(Investment domain) {
        if (domain == null) return null;
        return new InvestmentResponse(
                domain.getId(),
                domain.getName(),
                domain.getPlatform(),
                domain.getType(),
                domain.getInvestedAmount(),
                domain.getCurrentValue(),
                domain.getCurrency(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }
}
