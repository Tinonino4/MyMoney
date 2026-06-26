package com.mymoney.infrastructure.web.controller;

import com.mymoney.infrastructure.web.dto.CreateTransactionRequest;
import com.mymoney.infrastructure.web.dto.TransactionResponse;
import com.mymoney.infrastructure.security.JwtUserPrincipal;
import com.mymoney.domain.model.Transaction;
import com.mymoney.domain.model.Account;
import com.mymoney.domain.model.Category;
import com.mymoney.domain.port.in.ManageAccountUseCase;
import com.mymoney.domain.port.in.ManageCategoryUseCase;
import com.mymoney.domain.port.in.ManageTransactionUseCase;
import com.mymoney.infrastructure.web.mapper.TransactionMapper;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * CRUD de transacciones con paginación, filtros de fecha y búsqueda full-text.
 *
 * GET    /api/v1/transactions              → listado paginado
 * GET    /api/v1/transactions?from=&to=    → filtrado por rango de fechas
 * GET    /api/v1/transactions?q=keyword    → búsqueda full-text GIN (Postgres)
 * POST   /api/v1/transactions              → registrar transacción
 * GET    /api/v1/transactions/{id}         → detalle
 * DELETE /api/v1/transactions/{id}         → eliminar (revierte saldo)
 */
@RestController
@RequestMapping(path = "/api/transactions", version = "1")
@Tag(name = "Transactions", description = "CRUD de transacciones financieras y búsqueda")
public class TransactionController {

    private final ManageTransactionUseCase transactionUseCase;
    private final ManageAccountUseCase accountUseCase;
    private final ManageCategoryUseCase categoryUseCase;
    private final TransactionMapper mapper;

    public TransactionController(ManageTransactionUseCase transactionUseCase, ManageAccountUseCase accountUseCase, ManageCategoryUseCase categoryUseCase, TransactionMapper mapper) {
        this.transactionUseCase = transactionUseCase;
        this.accountUseCase = accountUseCase;
        this.categoryUseCase = categoryUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Listar y buscar", description = "Listado paginado con soporte para filtros por fecha y búsqueda full-text.")
    public ResponseEntity<Page<TransactionResponse>> list(
            Authentication auth,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        // Ordenación por defecto: más recientes primero
        var pageable = PageRequest.of(page, size, Sort.by("date").descending());

        Page<Transaction> pageResult;
        if (q != null && !q.isBlank()) {
            pageResult = transactionUseCase.search(userId, q, pageable);
        } else if (from != null && to != null) {
            pageResult = transactionUseCase.findByUserAndDateRange(userId, from, to, pageable);
        } else {
            pageResult = transactionUseCase.findByUser(userId, pageable);
        }

        // CQRS View Builder pattern (evitar N+1)
        Map<UUID, Account> accounts = accountUseCase.findActiveByUser(userId).stream()
                .collect(Collectors.toMap(Account::getId, Function.identity()));
        Map<UUID, Category> categories = categoryUseCase.findAllByUser(userId).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        Page<TransactionResponse> result = pageResult.map(tx -> {
            String accName = accounts.containsKey(tx.getAccountId()) ? accounts.get(tx.getAccountId()).getName() : "Unknown";
            Category cat = categories.get(tx.getCategoryId());
            Category parentCat = (cat != null && cat.getParentId() != null) ? categories.get(cat.getParentId()) : null;
            return mapper.toResponse(tx, accName, cat, parentCat);
        });

        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Operation(summary = "Crear transaccion", description = "Registra una nueva transacción y actualiza balance.")
    public ResponseEntity<TransactionResponse> create(
            Authentication auth,
            @Valid @RequestBody CreateTransactionRequest request) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        Transaction tx = transactionUseCase.create(userId, request.accountId(), request.categoryId(), request.date(), request.amount(), request.currency(), request.description(), request.notes());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(tx, userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle transaccion", description = "Obtiene los detalles de una transaccion.")
    public ResponseEntity<TransactionResponse> findById(Authentication auth,
                                                         @PathVariable UUID id) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        Transaction tx = transactionUseCase.findById(userId, id);
        return ResponseEntity.ok(toResponse(tx, userId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar transacción", description = "Actualiza una transacción existente y recalcula el balance.")
    public ResponseEntity<TransactionResponse> update(
            Authentication auth,
            @PathVariable UUID id,
            @Valid @RequestBody CreateTransactionRequest request) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        Transaction tx = transactionUseCase.update(userId, id, request.accountId(), request.categoryId(), request.date(), request.amount(), request.currency(), request.description(), request.notes());
        return ResponseEntity.ok(toResponse(tx, userId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrado transaccion", description = "Elimina de la base de datos y descuenta del balance.")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable UUID id) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        transactionUseCase.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Mapea una transacción de dominio a su DTO de respuesta,
     * resolviendo jerarquías de categorías en el proceso de forma segura.
     */
    private TransactionResponse toResponse(Transaction tx, UUID userId) {
        String accountName = accountUseCase.findById(userId, tx.getAccountId()).getName();
        Category category = null;
        Category parentCategory = null;

        if (tx.getCategoryId() != null) {
            // Cargar categorías del usuario para resolver el mapeo
            List<Category> allCategories = categoryUseCase.findAllByUser(userId);
            category = allCategories.stream()
                    .filter(c -> c.getId().equals(tx.getCategoryId()))
                    .findFirst()
                    .orElse(null);

            if (category != null && category.getParentId() != null) {
                UUID pId = category.getParentId();
                parentCategory = allCategories.stream()
                        .filter(c -> c.getId().equals(pId))
                        .findFirst()
                        .orElse(null);
            }
        }

        return mapper.toResponse(tx, accountName, category, parentCategory);
    }
}
