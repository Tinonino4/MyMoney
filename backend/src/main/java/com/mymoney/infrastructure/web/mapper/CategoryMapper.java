package com.mymoney.infrastructure.web.mapper;

import com.mymoney.domain.model.Category;
import com.mymoney.infrastructure.web.dto.CategoryResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        if (category == null) return null;
        return new CategoryResponse(
                category.getId(),
                category.getUserId(),
                category.getParentId(),
                category.getName(),
                category.getType(),
                category.getColorHex(),
                category.getIcon()
        );
    }
}
