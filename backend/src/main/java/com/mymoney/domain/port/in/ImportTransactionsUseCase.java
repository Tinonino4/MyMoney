package com.mymoney.domain.port.in;

import java.io.InputStream;
import java.util.UUID;

/**
 * Driving port — Use Case para importar transacciones desde Excel.
 *
 * Recibe un InputStream para ser agnóstico de Spring (no usa MultipartFile).
 * El adapter web convierte el MultipartFile a InputStream antes de llamar aquí.
 */
public interface ImportTransactionsUseCase {

    /**
     * Importa transacciones desde un stream Excel (formato ING/Santander).
     *
     * @param userId    propietario de las transacciones
     * @param accountId cuenta donde se registrarán
     * @param input     stream del fichero Excel
     * @return número de transacciones importadas (excluye duplicados)
     */
    int importFromExcel(UUID userId, UUID accountId, InputStream input);
}
