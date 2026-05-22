package com.crm.controller;

import com.crm.model.dto.analytics.BestPeriodResponse;
import com.crm.model.dto.analytics.SellerAnalyticsResponse;
import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.seller.SellerUpdateRequest;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.enums.PeriodType;
import com.crm.service.AnalyticsService;
import com.crm.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.crm.service.SellerService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/sellers")
@Validated
public class SellerController {

    private final SellerService sellerService;
    private final AnalyticsService analyticsService;
    private final TransactionService transactionService;

    public SellerController(
            SellerService sellerService,
            AnalyticsService analyticsService,
            TransactionService transactionService
    ) {
        this.sellerService = sellerService;
        this.analyticsService = analyticsService;
        this.transactionService = transactionService;
    }

    @PostMapping()
    public ResponseEntity<SellerResponse> createSeller(
            @RequestBody @Valid SellerRequest request
    ) {
        SellerResponse response = sellerService.CreateSeller(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping()
    public ResponseEntity<List<SellerResponse>> getSellers() {
        List<SellerResponse> response = sellerService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerResponse> getSeller(
            @PathVariable @Positive(message = "invalid id") Long id
    ) {
        SellerResponse response = sellerService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getUserTransactions(
            @PathVariable @Positive(message = "invalid id") Long id
    ) {
        List<TransactionResponse> response = transactionService.findBySellerId(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerResponse> updateSeller(
            @PathVariable @Positive(message = "invalid id") Long id,
            @RequestBody SellerUpdateRequest request
    ) {
        SellerResponse response = sellerService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSellerById(
            @PathVariable @Positive(message = "invalid id") Long id
    ) {
        sellerService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // Analytics
    @GetMapping("/top-seller")
    public SellerAnalyticsResponse getTopPerformerByPeriod(
            @RequestParam PeriodType period
    ) {
        return analyticsService.getTopSellerByPeriod(period);
    }

    @GetMapping("/sum-bellow")
    public List<SellerAnalyticsResponse> getSellersBelowTotalAmount(
            @RequestParam @Positive(message = "invalid id") BigDecimal amount,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime from,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime to
    ) {
        return analyticsService.getSellerWithSumBellowThatValue(amount, from, to);
    }

    @GetMapping("/sum-bellow-by-period")
    public List<SellerAnalyticsResponse> getSellersBelowTotalAmountByPeriod(
            @RequestParam @Positive(message = "invalid amount") BigDecimal amount,
            @RequestParam PeriodType period
    ) {
        return analyticsService.getSellerWithSumBellowThatValueByPeriod(amount, period);
    }

    @GetMapping("/{id}/best-transaction-period")
    public BestPeriodResponse getBestTransactionPeriod(
            @PathVariable @Positive(message = "invalid id") Long id,
            @RequestParam(defaultValue = "10") int window
    ) {
        return analyticsService.getBestPeriodForSeller(id, window);
    }
}