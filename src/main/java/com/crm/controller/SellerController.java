package com.crm.controller;

import com.crm.model.dto.analytics.BestPeriodResponse;
import com.crm.model.dto.analytics.SellerAnalyticsResponse;
import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.seller.SellerUpdateRequest;
import com.crm.model.enums.PeriodType;
import com.crm.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.crm.service.SellerService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/sellers")
public class SellerController {

    private final SellerService sellerService;
    private final AnalyticsService analyticsService;

    public SellerController(SellerService sellerService, AnalyticsService analyticsService) {
        this.sellerService = sellerService;
        this.analyticsService = analyticsService;
    }

    @PostMapping("/")
    public ResponseEntity<SellerResponse> createSeller(
            @RequestBody SellerRequest request
    ) {
        SellerResponse response = sellerService.CreateSeller(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/")
    public ResponseEntity<List<SellerResponse>> getSellers() {
        List<SellerResponse> response = sellerService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerResponse> getSeller(
            @PathVariable Long id
    ) {
        SellerResponse response = sellerService.findById(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerResponse> updateSeller(
            @PathVariable Long id,
            @RequestBody SellerUpdateRequest request
    ) {
        SellerResponse response = sellerService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSellerById(
            @PathVariable Long id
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

    @GetMapping("/low-transaction-sum")
    public List<SellerAnalyticsResponse> getSellersBelowTotalAmount(
            @RequestParam BigDecimal amount,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime from,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime to
    ) {
        return analyticsService.getSellerWithSumBellowThatValue(amount, from, to);
    }

    @GetMapping("/low-transaction-sum")
    public List<SellerAnalyticsResponse> getSellersBelowTotalAmountByPeriod(
            @RequestParam BigDecimal amount,
            @RequestParam PeriodType period
    ) {
        return analyticsService.getSellerWithSumBellowThatValueByPeriod(amount, period);
    }

    @GetMapping("/{id}/best-transaction-period")
    public BestPeriodResponse getBestTransactionPeriod(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") int window
    ) {
        return analyticsService.getBestPeriodForSeller(id, window);
    }
}