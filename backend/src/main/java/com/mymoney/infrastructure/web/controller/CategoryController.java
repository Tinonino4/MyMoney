package com.mymoney.infrastructure.web.controller;

import com.mymoney.infrastructure.web.dto.CategoryResponse;
import com.mymoney.infrastructure.web.dto.CreateCategoryRequest;
import com.mymoney.infrastructure.security.JwtUserPrincipal;
import com.mymoney.domain.port.in.ManageCategoryUseCase;
import com.mymoney.infrastructure.web.mapper.CategoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/categories", version = "1")
@Tag(name = "Categories", description = "Gestión de categorías globales y del usuario.")
public class CategoryController {

    private final ManageCategoryUseCase categoryUseCase;
    private final CategoryMapper mapper;

    public CategoryController(ManageCategoryUseCase categoryUseCase, CategoryMapper mapper) {
        this.categoryUseCase = categoryUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Obtener categorías", description = "Recupera todas las categorías a las que tiene acceso el usuario, incluyendo las globales por defecto.")
    public ResponseEntity<List<CategoryResponse>> findAll(Authentication auth) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        return ResponseEntity.ok(categoryUseCase.findAllByUser(userId).stream().map(mapper::toResponse).toList());
    }

    @PostMapping
    @Operation(summary = "Crear categoría", description = "Crea una nueva categoría personalizada para el usuario autenticado.")
    public ResponseEntity<CategoryResponse> create(
            Authentication auth,
            @Valid @RequestBody CreateCategoryRequest request) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        CategoryResponse response = mapper.toResponse(categoryUseCase.create(userId, request.parentId(), request.name(), request.type(), request.colorHex(), request.icon()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría", description = "Actualiza los detalles de una categoría existente.")
    public ResponseEntity<CategoryResponse> update(
            Authentication auth,
            @PathVariable UUID id,
            @Valid @RequestBody CreateCategoryRequest request) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        CategoryResponse response = mapper.toResponse(categoryUseCase.update(userId, id, request.parentId(), request.name(), request.type(), request.colorHex(), request.icon()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/transactions/count")
    @Operation(summary = "Contar movimientos", description = "Cuenta cuántos movimientos tienen asignada esta categoría.")
    public ResponseEntity<Long> countTransactions(Authentication auth, @PathVariable UUID id) {
        return ResponseEntity.ok(categoryUseCase.countTransactions(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar categoría", description = "Borra la categoría indicada si pertenece al usuario. Si tiene movimientos, se puede indicar una 'reassignTo' para moverlos.")
    public ResponseEntity<Void> delete(
            Authentication auth,
            @PathVariable UUID id,
            @RequestParam(required = false) UUID reassignTo) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        categoryUseCase.delete(userId, id, reassignTo);
        return ResponseEntity.noContent().build();
    }
}
