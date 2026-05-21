package com.crm.controller;

import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.seller.SellerUpdateRequest;
import com.crm.model.entity.Seller;
import com.crm.model.mapper.SellerMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.crm.service.SellerService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/sellers")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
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

    @GetMapping("/top-performer")
    public String getTopPerformerByPeriod() {
        return "get top by period";
    }

    @GetMapping("/low-transaction-sum")
    public String getSellersBelowTotalAmount() {
        return "getSellersBelowTotalAmount";
    }


    @GetMapping("/{id}/best-transaction-period")
    public String getBestTransactionPeriod(@PathVariable String id) {
        return "getSellersBelowTotalAmount";
    }
}