package com.crm.model.dto.transactions;

import com.crm.model.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotNull(message = "Seller id is required field")
        Long sellerId,

        @NotNull(message = "Amount is required field")
        @Positive(message = "Amount must be positive")
        BigDecimal amount,

        @NotNull(message = "Payment type is required field")
        PaymentType paymentType
) {
}
