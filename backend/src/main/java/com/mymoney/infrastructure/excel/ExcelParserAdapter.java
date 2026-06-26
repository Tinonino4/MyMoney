package com.mymoney.infrastructure.excel;

import com.mymoney.domain.model.Transaction;
import com.mymoney.domain.port.out.ExcelParser;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class ExcelParserAdapter implements ExcelParser {

    @Override
    public List<Transaction> parseSantander(UUID accountId, InputStream data) {
        List<Transaction> transactions = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(data)) {
            Sheet sheet = workbook.getSheetAt(0);
            boolean headerFound = false;
            for (Row row : sheet) {
                if (!headerFound) {
                    if (isSantanderHeader(row)) headerFound = true;
                    continue;
                }
                
                Transaction transaction = parseSantanderRow(accountId, row);
                if (transaction != null) transactions.add(transaction);
            }
        } catch (Exception e) {
            log.error("Error parsing Santander Excel", e);
        }
        return transactions;
    }

    @Override
    public List<Transaction> parseING(UUID accountId, InputStream data) {
        List<Transaction> transactions = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(data)) {
            Sheet sheet = workbook.getSheetAt(0);
            boolean headerFound = false;
            for (Row row : sheet) {
                if (!headerFound) {
                    if (isINGHeader(row)) headerFound = true;
                    continue;
                }
                
                Transaction transaction = parseINGRow(accountId, row);
                if (transaction != null) transactions.add(transaction);
            }
        } catch (Exception e) {
            log.error("Error parsing ING Excel", e);
        }
        return transactions;
    }

    @Override
    public List<Transaction> parseAuto(UUID accountId, InputStream data) {
        try {
            // Cargar el workbook completo en memoria para poder inspeccionarlo y luego parsearlo
            try (Workbook workbook = WorkbookFactory.create(data)) {
                Sheet sheet = workbook.getSheetAt(0);
                
                // Detectar el formato del banco escaneando las primeras 20 filas
                boolean isSantander = false;
                boolean isING = false;
                
                for (int i = 0; i <= Math.min(20, sheet.getLastRowNum()); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null) {
                        if (isSantanderHeader(row)) {
                            isSantander = true;
                            break;
                        }
                        if (isINGHeader(row)) {
                            isING = true;
                            break;
                        }
                    }
                }
                
                List<Transaction> transactions = new ArrayList<>();
                if (isSantander) {
                    log.info("Auto-detected bank format: SANTANDER");
                    boolean headerFound = false;
                    for (Row row : sheet) {
                        if (!headerFound) {
                            if (isSantanderHeader(row)) headerFound = true;
                            continue;
                        }
                        Transaction transaction = parseSantanderRow(accountId, row);
                        if (transaction != null) transactions.add(transaction);
                    }
                } else if (isING) {
                    log.info("Auto-detected bank format: ING");
                    boolean headerFound = false;
                    for (Row row : sheet) {
                        if (!headerFound) {
                            if (isINGHeader(row)) headerFound = true;
                            continue;
                        }
                        Transaction transaction = parseINGRow(accountId, row);
                        if (transaction != null) transactions.add(transaction);
                    }
                } else {
                    log.warn("Could not auto-detect bank format from Excel sheet. Trying Santander as fallback.");
                    boolean headerFound = false;
                    for (Row row : sheet) {
                        if (!headerFound) {
                            if (isSantanderHeader(row)) headerFound = true;
                            continue;
                        }
                        Transaction transaction = parseSantanderRow(accountId, row);
                        if (transaction != null) transactions.add(transaction);
                    }
                }
                return transactions;
            }
        } catch (Exception e) {
            log.error("Error in auto-detect and parse Excel", e);
            return new ArrayList<>();
        }
    }

    private boolean isSantanderHeader(Row row) {
        Cell cell = row.getCell(2);
        return cell != null && cell.getCellType() == CellType.STRING && 
               cell.getStringCellValue().contains("CONCEPTO");
    }

    private boolean isINGHeader(Row row) {
        Cell cell = row.getCell(3);
        return cell != null && cell.getCellType() == CellType.STRING && 
               cell.getStringCellValue().contains("DESCRIPCIÓN");
    }

    private Transaction parseSantanderRow(UUID accountId, Row row) {
        try {
            LocalDateTime date = toLocalDateTime(row.getCell(0).getDateCellValue());
            String concept = row.getCell(2).getStringCellValue();
            BigDecimal amount = new BigDecimal(String.valueOf(row.getCell(3).getNumericCellValue()));
            
            return createTransaction(accountId, date, concept, amount);
        } catch (Exception e) {
            return null;
        }
    }

    private Transaction parseINGRow(UUID accountId, Row row) {
        try {
            LocalDateTime date = toLocalDateTime(row.getCell(0).getDateCellValue());
            String concept = row.getCell(3).getStringCellValue();
            BigDecimal amount = new BigDecimal(String.valueOf(row.getCell(5).getNumericCellValue()));
            
            return createTransaction(accountId, date, concept, amount);
        } catch (Exception e) {
            return null;
        }
    }

    private Transaction createTransaction(UUID accountId, LocalDateTime date, String description, BigDecimal amount) {
        // Generamos un originalHash simple para identificar duplicados basados en fecha, info y dinero
        String originalHash = String.valueOf((accountId.toString() + date.toString() + description + amount.toString()).hashCode());

        return Transaction.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .date(date)
                .description(description)
                .amount(amount)
                .currency("EUR")
                .originalHash(originalHash)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
