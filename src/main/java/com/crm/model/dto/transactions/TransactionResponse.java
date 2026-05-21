package com.crm.model.dto.transactions;

import com.crm.model.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long Id,
        Long sellerId,
        BigDecimal amount,
        PaymentType paymentType,
        LocalDateTime transactionDate
) {
}
