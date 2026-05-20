package com.crm.controller;

import org.springframework.web.bind.annotation.*;

@RestController
public class SellerController {

    @PostMapping("/sellers")
    public String createSeller() {
        return "create seller";
    }

    @GetMapping("/sellers")
    public String getSellers() {
        return "get seller";
    }

    @GetMapping("/sellers/{id}")
    public String getSeller(@PathVariable String id) {
        return id;
    }

    @PatchMapping("sellers/{id}")
    public String updateSeller(@PathVariable String id) {
       return "update seller";
    }

    @DeleteMapping("/sellers/{id}")
    public String deleteSellerById(@PathVariable String id) {
        return "delete seller";
    }

    @GetMapping("sellers/top-performer")
    public String getTopPerformerByPeriod() {
        return "get top by period";
    }

    @GetMapping("sellers/low-transaction-sum")
    public String getSellersBelowTotalAmount() {
        return "getSellersBelowTotalAmount";
    }


    @GetMapping("sellers/{id}/best-transaction-period")
    public String getBestTransactionPeriod(@PathVariable String id) {
        return "getSellersBelowTotalAmount";
    }
}