package com.crm.exceptions;

public class ExceptionSellerNotFound extends RuntimeException {
    public ExceptionSellerNotFound(Long id) {
        super("Seller " + id + " not found");
    }
}