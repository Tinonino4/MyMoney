package com.mymoney.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCategoryRequest(
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(description = "Nombre de la categoría", example = "Comida")
    String name,

    @NotBlank(message = "Category type is required")
    @Schema(description = "Tipo (income, expense, transfer)", example = "expense")
    String type,

    @Schema(description = "Color en formato HEX", example = "#FF5733")
    String colorHex,

    @Schema(description = "Icono o emoji representativo", example = "🍔")
    String icon,

    @Schema(description = "ID de la categoría padre, usar sólo para subcategorías", example = "null")
    UUID parentId
) {}
