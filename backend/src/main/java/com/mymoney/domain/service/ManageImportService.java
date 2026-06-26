package com.mymoney.domain.service;

import com.mymoney.domain.model.Transaction;
import com.mymoney.domain.port.in.ImportTransactionsUseCase;
import com.mymoney.domain.port.out.ExcelParser;
import com.mymoney.domain.port.out.TransactionRepository;
import lombok.RequiredArgsConstructor;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

/**
 * Domain service — importación de transacciones desde Excel.
 * SIN @Service: se registra como @Bean en ApplicationConfig.
 */
@RequiredArgsConstructor
public class ManageImportService implements ImportTransactionsUseCase {

    private final ExcelParser excelParser;
    private final TransactionRepository transactionRepository;

    @Override
    public int importFromExcel(UUID userId, UUID accountId, InputStream input) {
        // Parseo automático con detección del formato bancario (Santander vs ING)
        List<Transaction> transactions = excelParser.parseAuto(accountId, input);

        int count = 0;
        if (transactions != null) {
            for (Transaction tx : transactions) {
                tx.setUserId(userId);
                // Evitar duplicados si el hash ya existe
                if (tx.getOriginalHash() != null && transactionRepository.existsByOriginalHash(tx.getOriginalHash())) {
                    continue;
                }
                transactionRepository.save(tx);
                count++;
            }
        }
        
        return count;
    }
}
