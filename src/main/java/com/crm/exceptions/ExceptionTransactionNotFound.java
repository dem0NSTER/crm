package com.crm.exceptions;

public class ExceptionTransactionNotFound extends RuntimeException {
    public ExceptionTransactionNotFound(Long id) {
        super("Transaction " + id + " not found");
    }
}
