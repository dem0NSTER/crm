package com.crm.service;

import com.crm.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    final private TransactionRepository transactionRepository;

    
}
