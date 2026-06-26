package com.mymoney.infrastructure.web.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones usando ProblemDetail (RFC 7807).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage());
        problemDetail.setTitle("Recurso No Encontrado");
        return problemDetail;
    }

    @ExceptionHandler(com.mymoney.domain.exception.DomainException.class)
    public ProblemDetail handleDomainException(com.mymoney.domain.exception.DomainException ex) {
        // Podríamos mapear a otros status HTTP según un errorCode si fuera necesario.
        // Asumimos 400 Bad Request por defecto.
        HttpStatus status = HttpStatus.BAD_REQUEST;
        
        if ("EMAIL_ALREADY_EXISTS".equals(ex.getCode())) {
            status = HttpStatus.CONFLICT;
        } else if ("INVALID_CREDENTIALS".equals(ex.getCode())) {
            status = HttpStatus.UNAUTHORIZED;
        }

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                status,
                ex.getMessage());
        problemDetail.setTitle("Error de Negocio");
        problemDetail.setProperty("errorCode", ex.getCode());
        return problemDetail;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas");
        problemDetail.setTitle("Autenticación Fallida");
        return problemDetail;
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ProblemDetail handleUsernameNotFound(UsernameNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Usuario no encontrado");
        problemDetail.setTitle("Autenticación Fallida");
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Errores de validación");
        problemDetail.setTitle("Validación Fallida");
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ha ocurrido un error interno. Revisa los logs.");
        problemDetail.setTitle("Error Interno del Servidor");
        return problemDetail;
    }
}
