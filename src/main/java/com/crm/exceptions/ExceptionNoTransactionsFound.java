package com.crm.exceptions;

import java.time.LocalDateTime;

public class ExceptionNoTransactionsFound extends RuntimeException {
    public ExceptionNoTransactionsFound(LocalDateTime from, LocalDateTime to) {
        super("No transactions found at " + from + " to " + to);
    }

    public ExceptionNoTransactionsFound() {
        super("No transactions found");
    }
}
