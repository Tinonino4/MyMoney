package com.mymoney.infrastructure.web.mapper;

import com.mymoney.infrastructure.web.dto.TransactionResponse;
import com.mymoney.domain.model.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction tx, String accountName, com.mymoney.domain.model.Category category, com.mymoney.domain.model.Category parentCategory) {
        return new TransactionResponse(
                tx.getId(),
                tx.getAccountId(),
                accountName,
                tx.getCategoryId(),
                category != null ? category.getName() : null,
                category != null ? category.getIcon() : null,
                category != null ? category.getType() : null,
                parentCategory != null ? parentCategory.getId() : null,
                parentCategory != null ? parentCategory.getName() : null,
                parentCategory != null ? parentCategory.getIcon() : null,
                tx.getAmount(),
                tx.getCurrency(),
                tx.getDate(),
                tx.getDescription(),
                tx.getNotes(),
                tx.getCreatedAt()
        );
    }
}
