package com.crm.service;

import com.crm.exceptions.ExceptionSellerNotFound;
import com.crm.exceptions.ExceptionTransactionNotFound;
import com.crm.model.dto.transactions.TransactionRequest;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.entity.Seller;
import com.crm.model.entity.Transaction;
import com.crm.model.mapper.TransactionMapper;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    final private TransactionRepository transactionRepository;
    final private SellerRepository sellerRepository;

    public TransactionResponse CreateTransaction(
            TransactionRequest transactionToCreate
    ) {
        Seller seller = sellerRepository
                .findByIdAndDeletedAtIsNull(transactionToCreate.sellerId())
                .orElseThrow(() -> new ExceptionSellerNotFound(transactionToCreate.sellerId()));

        Transaction transaction = new Transaction();
        transaction.setSeller(seller);
        transaction.setAmount(transactionToCreate.amount());
        transaction.setPaymentType(transactionToCreate.paymentType());
        transaction.setTransactionDate(LocalDateTime.now());

        Transaction savedTransactions = transactionRepository.save(transaction);
        return TransactionMapper.EntityToDto(savedTransactions);
    }

    public List<TransactionResponse> findAll() {
        List<Transaction> transactions = transactionRepository.findAll();
        return TransactionMapper.EntityToDto(transactions);
    }

    public TransactionResponse findById(Long id) {
        Transaction transaction = transactionRepository
                .findById(id)
                .orElseThrow(() -> new ExceptionTransactionNotFound(id));
        return TransactionMapper.EntityToDto(transaction);
    }

    public List<TransactionResponse> findBySellerId(Long sellerId) {
        if (!sellerRepository.existsByIdAndDeletedAtIsNull(sellerId)) {
            throw new ExceptionSellerNotFound(sellerId);
        }

        List<Transaction> transactions = transactionRepository.findBySellerId(sellerId);
        return TransactionMapper.EntityToDto(transactions);
    }
}
