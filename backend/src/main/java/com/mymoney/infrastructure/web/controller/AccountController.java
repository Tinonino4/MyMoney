package com.mymoney.infrastructure.web.controller;

import com.mymoney.infrastructure.web.dto.AccountResponse;
import com.mymoney.infrastructure.web.dto.CreateAccountRequest;
import com.mymoney.infrastructure.security.JwtUserPrincipal;
import com.mymoney.domain.port.in.ManageAccountUseCase;
import com.mymoney.infrastructure.web.mapper.AccountMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * CRUD de cuentas bancarias.
 *
 * Todas las rutas inyectan el userId desde el JWT (no desde la URL),
 * garantizando el aislamiento multi-tenant sin exponer el userId al cliente.
 *
 * GET    /api/v1/accounts        → listar cuentas activas
 * POST   /api/v1/accounts        → crear cuenta
 * GET    /api/v1/accounts/{id}   → detalle de cuenta
 * DELETE /api/v1/accounts/{id}   → desactivar cuenta (soft-delete)
 */
@RestController
@RequestMapping(path = "/api/accounts", version = "1")
@Tag(name = "Accounts", description = "CRUD de cuentas bancarias (Checking, Savings, Investment)")
public class AccountController {

    private final ManageAccountUseCase accountUseCase;
    private final AccountMapper mapper;

    public AccountController(ManageAccountUseCase accountUseCase, AccountMapper mapper) {
        this.accountUseCase = accountUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Listar cuentas", description = "Devuelve todas las cuentas activas del usuario actual.")
    public ResponseEntity<List<AccountResponse>> listActive(Authentication auth) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        return ResponseEntity.ok(accountUseCase.findActiveByUser(userId).stream().map(mapper::toResponse).toList());
    }

    @PostMapping
    @Operation(summary = "Crear cuenta", description = "Crea una nueva cuenta bancaria para el usuario autenticado.")
    public ResponseEntity<AccountResponse> create(
            Authentication auth,
            @Valid @RequestBody CreateAccountRequest request) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        AccountResponse created = mapper.toResponse(accountUseCase.create(userId, request.name(), request.type(), request.currency(), request.initialBalance()));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de origen", description = "Obtiene los detalles de una cuenta específica dado su ID.")
    public ResponseEntity<AccountResponse> findById(Authentication auth,
                                                     @PathVariable UUID id) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        return ResponseEntity.ok(mapper.toResponse(accountUseCase.findById(userId, id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar cuenta", description = "Realiza un borrado lógico (soft-delete) de la cuenta indicada.")
    public ResponseEntity<AccountResponse> deactivate(Authentication auth,
                                                       @PathVariable UUID id) {
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();
        return ResponseEntity.ok(mapper.toResponse(accountUseCase.deactivate(userId, id)));
    }
}
