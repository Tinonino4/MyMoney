package com.mymoney.infrastructure.web.controller;

import com.mymoney.domain.model.Investment;
import com.mymoney.domain.port.in.ManageInvestmentUseCase;
import com.mymoney.infrastructure.security.JwtUserPrincipal;
import com.mymoney.infrastructure.web.dto.CreateInvestmentRequest;
import com.mymoney.infrastructure.web.dto.FundInvestmentRequest;
import com.mymoney.infrastructure.web.dto.InvestmentResponse;
import com.mymoney.infrastructure.web.dto.UpdateInvestmentValueRequest;
import com.mymoney.infrastructure.web.mapper.InvestmentMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping(path = "/api/investments", version = "1")
@RequiredArgsConstructor
public class InvestmentController {

    private final ManageInvestmentUseCase manageInvestmentUseCase;
    private final InvestmentMapper investmentMapper;

    @GetMapping
    public ResponseEntity<List<InvestmentResponse>> getAllInvestments(
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        List<Investment> investments = manageInvestmentUseCase.findByUser(principal.userId());
        return ResponseEntity.ok(investments.stream()
                .map(investmentMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvestmentResponse> getInvestmentById(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID id) {
        Investment investment = manageInvestmentUseCase.findById(id, principal.userId());
        return ResponseEntity.ok(investmentMapper.toResponse(investment));
    }

    @PostMapping
    public ResponseEntity<InvestmentResponse> createInvestment(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody CreateInvestmentRequest request) {
        
        Investment newInvestment = Investment.builder()
                .userId(principal.userId())
                .name(request.name())
                .platform(request.platform())
                .type(request.type())
                .investedAmount(request.initialAmount())
                .currentValue(request.initialAmount())
                .currency(request.currency())
                .build();
                
        Investment created = manageInvestmentUseCase.create(newInvestment);
        return ResponseEntity.status(HttpStatus.CREATED).body(investmentMapper.toResponse(created));
    }

    @PatchMapping("/{id}/value")
    public ResponseEntity<InvestmentResponse> updateInvestmentValue(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateInvestmentValueRequest request) {
        Investment updated = manageInvestmentUseCase.updateValue(
                id,
                principal.userId(),
                request.newValue()
        );
        return ResponseEntity.ok(investmentMapper.toResponse(updated));
    }

    @PostMapping("/{id}/fund")
    public ResponseEntity<InvestmentResponse> addFunds(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody FundInvestmentRequest request) {
        Investment updated = manageInvestmentUseCase.addFunds(
                id,
                principal.userId(),
                request.amount()
        );
        return ResponseEntity.ok(investmentMapper.toResponse(updated));
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<InvestmentResponse> withdrawFunds(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody FundInvestmentRequest request) {
        Investment updated = manageInvestmentUseCase.withdrawFunds(
                id,
                principal.userId(),
                request.amount()
        );
        return ResponseEntity.ok(investmentMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvestment(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID id) {
        manageInvestmentUseCase.delete(id, principal.userId());
        return ResponseEntity.noContent().build();
    }
}
