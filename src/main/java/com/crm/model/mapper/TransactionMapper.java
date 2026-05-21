package com.crm.model.mapper;

import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.transactions.TransactionRequest;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.entity.Seller;
import com.crm.model.entity.Transaction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class TransactionMapper {

    public static Transaction DtoToEntity(TransactionRequest request, Seller seller) {
        Transaction transaction = new Transaction();
        transaction.setSeller(seller);
        transaction.setAmount(request.amount());
        transaction.setPaymentType(request.paymentType());
        transaction.setTransactionDate(LocalDateTime.now());
        return transaction;
    }

    public static TransactionResponse EntityToDto(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSeller().getId(),
                transaction.getAmount(),
                transaction.getPaymentType(),
                transaction.getTransactionDate()
        );
    }

    public static List<TransactionResponse> EntityToDto(List<Transaction> transactions) {
        List<TransactionResponse> response = new ArrayList<>();

        for (Transaction item : transactions) {
            response.add(EntityToDto(item));
        }

        return response;
    }
}
