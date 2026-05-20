package com.crm.controller;

import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {

    @PostMapping("/transactions")
    public String createTransaction() {
        return "create seller";
    }

    @GetMapping("/transactions")
    public String getTransactions() {
        return "get seller";
    }

    @GetMapping("/transactions/{id}")
    public String getTransaction(@PathVariable String id) {
        return id;
    }

    @PatchMapping("transactions/{id}")
    public String updateTransaction(@PathVariable String id) {
        return "update seller";
    }

    @DeleteMapping("/transactions/{id}")
    public String deleteTransactionById(@PathVariable String id) {
        return "delete seller";
    }
}
