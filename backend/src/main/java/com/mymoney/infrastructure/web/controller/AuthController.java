package com.mymoney.infrastructure.web.controller;

import com.mymoney.infrastructure.web.dto.AuthResponse;
import com.mymoney.infrastructure.web.dto.CreateUserRequest;
import com.mymoney.infrastructure.web.dto.LoginRequest;
import com.mymoney.domain.port.in.AuthUseCase;
import com.mymoney.infrastructure.security.JwtService;
import com.mymoney.domain.model.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador de autenticación.
 * Gestiona registro y login de usuarios.
 */
@RestController
@RequestMapping(path = "/api/auth", version = "1")
@Tag(name = "Authentication", description = "Registro y login de usuarios con JWT")
public class AuthController {

    private final JwtService jwtService;
    private final AuthUseCase authUseCase;

    public AuthController(JwtService jwtService, AuthUseCase authUseCase) {
        this.jwtService = jwtService;
        this.authUseCase = authUseCase;
    }

    /**
     * Registra un nuevo usuario.
     */
    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea un nuevo usuario en el sistema a partir de su email y contraseña.")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid CreateUserRequest request) {
        User user = authUseCase.register(request.email(), request.password(), request.baseCurrency(), request.timezone());
        org.springframework.security.core.userdetails.UserDetails userDetails = 
            org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail()).password("").roles(user.getRole().name()).build();
        String token = jwtService.generateToken(userDetails, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, user.getEmail(), user.getBaseCurrency()));
    }

    /**
     * Autentica un usuario y retorna el token JWT.
     */
    @PostMapping("/login")
    @Operation(summary = "Login de usuario", description = "Autentica con email y contraseña y devuelve un token JWT.")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        User user = authUseCase.login(request.email(), request.password());
        org.springframework.security.core.userdetails.UserDetails userDetails = 
            org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail()).password("").roles(user.getRole().name()).build();
        String token = jwtService.generateToken(userDetails, user.getId());
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getBaseCurrency()));
    }
}
