package com.crm.service;

import com.crm.exceptions.ExceptionSellerNotFound;
import com.crm.model.dto.transactions.TransactionRequest;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.entity.Seller;
import com.crm.model.entity.Transaction;
import com.crm.model.enums.PaymentType;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldCreateTransactionForExistingSeller() {
        Seller seller = new Seller();
        seller.setId(1L);
        seller.setName("John");
        seller.setContactInfo("telegram");
        seller.setRegistrationDate(LocalDateTime.of(2026, 1, 1, 10, 0));

        when(sellerRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(seller));
        when(transactionRepository.save(org.mockito.ArgumentMatchers.any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction transaction = invocation.getArgument(0);
                    transaction.setId(10L);
                    return transaction;
                });

        TransactionResponse result = transactionService.CreateTransaction(
                new TransactionRequest(1L, BigDecimal.valueOf(500), PaymentType.CASH)
        );

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction savedTransaction = transactionCaptor.getValue();
        assertThat(savedTransaction.getSeller()).isEqualTo(seller);
        assertThat(savedTransaction.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(500));
        assertThat(savedTransaction.getPaymentType()).isEqualTo(PaymentType.CASH);
        assertThat(savedTransaction.getTransactionDate()).isNotNull();

        assertThat(result.Id()).isEqualTo(10L);
        assertThat(result.sellerId()).isEqualTo(1L);
        assertThat(result.amount()).isEqualByComparingTo(BigDecimal.valueOf(500));
        assertThat(result.paymentType()).isEqualTo(PaymentType.CASH);
    }

    @Test
    void shouldThrowWhenCreatingTransactionForMissingSeller() {
        when(sellerRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.CreateTransaction(
                new TransactionRequest(1L, BigDecimal.valueOf(500), PaymentType.CASH)
        )).isInstanceOf(ExceptionSellerNotFound.class);

        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any(Transaction.class));
    }
}
