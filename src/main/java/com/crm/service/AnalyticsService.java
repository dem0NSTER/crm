package com.crm.service;

import com.crm.exceptions.ExceptionNoTransactionsFound;
import com.crm.repository.TransactionRepository;
import com.crm.repository.projections.SellerTotalProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    final private TransactionRepository transactionRepository;

    public SellerTotalProjection getTopSeller(
            LocalDateTime from,
            LocalDateTime to
    ) {
        return transactionRepository
                .findSellerTotalsByPeriod(from, to)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ExceptionNoTransactionsFound(from, to));
    }
}
