package com.mymoney.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record CategoryResponse(
    @Schema(description = "ID único de la categoría")
    UUID id,

    @Schema(description = "ID del usuario propietario (nulo si es global)")
    UUID userId,

    @Schema(description = "ID de la categoría padre, si es una subcategoría")
    UUID parentId,

    @Schema(description = "Nombre descriptivo de la categoría")
    String name,

    @Schema(description = "Tipo de movimiento (income, expense, transfer)")
    String type,

    @Schema(description = "Color en formato HEX")
    String colorHex,

    @Schema(description = "Icono o código de emoji")
    String icon
) {}
