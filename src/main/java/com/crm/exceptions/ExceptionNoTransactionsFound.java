package com.crm.exceptions;

import java.time.LocalDateTime;

public class ExceptionNoTransactionsFound extends RuntimeException {
    public ExceptionNoTransactionsFound(LocalDateTime from, LocalDateTime to) {
        super("No transactions found at " + from + " to " + to);
    }
}
