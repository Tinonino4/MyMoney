package com.mymoney.infrastructure.web.controller;

import com.mymoney.domain.model.User;
import com.mymoney.domain.port.out.UserRepository;
import com.mymoney.infrastructure.security.JwtUserPrincipal;
import com.mymoney.domain.port.in.ImportTransactionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/import", version = "1")
@Tag(name = "Import", description = "Endpoints para la importación masiva de datos bancarios")
public class ImportController {

    private final ImportTransactionsUseCase importUseCase;

    public ImportController(ImportTransactionsUseCase importUseCase) {
        this.importUseCase = importUseCase;
    }

    @PostMapping("/transactions")
    @Operation(summary = "Importar transacciones desde Excel", description = "Procesa ficheros .xls de bancos (Santander/ING) y registra nuevos movimientos.")
    public ResponseEntity<?> importTransactions(
            Authentication auth,
            @RequestParam("accountId") UUID accountId,
            @RequestParam("file") MultipartFile file) {
        
        UUID userId = JwtUserPrincipal.fromAuthentication(auth).userId();

        try {
            int count = importUseCase.importFromExcel(userId, accountId, file.getInputStream());
            return ResponseEntity.ok(Map.of(
                "message", "Importación completada con éxito",
                "count", count
            ));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
