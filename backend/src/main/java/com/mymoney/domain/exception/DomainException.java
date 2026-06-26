package com.mymoney.domain.exception;

/**
 * Excepción base de dominio — agnóstica de frameworks.
 *
 * Representa un error de negocio con un código identificable
 * para que la capa de infraestructura lo mapee a la respuesta HTTP apropiada.
 */
public class DomainException extends RuntimeException {

    private final String code;

    public DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public DomainException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
