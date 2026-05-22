package com.crm.controller;

import com.crm.exceptions.ExceptionTransactionNotFound;
import com.crm.model.dto.transactions.TransactionRequest;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.enums.PaymentType;
import com.crm.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateTransaction() throws Exception {

        TransactionRequest request = new TransactionRequest(
                1L,
                BigDecimal.valueOf(500),
                PaymentType.CASH
        );

        TransactionResponse response = new TransactionResponse(
                1L,
                1L,
                BigDecimal.valueOf(500),
                PaymentType.CASH,
                LocalDateTime.now()
        );

        when(transactionService.CreateTransaction(any()))
                .thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sellerId").value(1))
                .andExpect(jsonPath("$.amount").value(500));
    }

    @Test
    void shouldReturnAllTransactions() throws Exception {

        TransactionResponse response = new TransactionResponse(
                1L,
                1L,
                BigDecimal.valueOf(500),
                PaymentType.CASH,
                LocalDateTime.now()
        );

        when(transactionService.findAll())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sellerId").value(1))
                .andExpect(jsonPath("$[0].amount").value(500));
    }

    @Test
    void shouldReturnTransactionById() throws Exception {

        TransactionResponse response = new TransactionResponse(
                1L,
                1L,
                BigDecimal.valueOf(500),
                PaymentType.CASH,
                LocalDateTime.now()
        );

        when(transactionService.findById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Id").value(1))
                .andExpect(jsonPath("$.sellerId").value(1))
                .andExpect(jsonPath("$.amount").value(500));
    }

    @Test
    void shouldReturn400ForInvalidId() throws Exception {

        mockMvc.perform(get("/transactions/-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreateTransactionWithInvalidBody() throws Exception {

        TransactionRequest request = new TransactionRequest(
                1L,
                BigDecimal.valueOf(-500),
                PaymentType.CASH
        );

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.amount").value("Amount must be positive"));
    }

    @Test
    void shouldReturn400ForInvalidPaymentType() throws Exception {

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sellerId": 1,
                                  "amount": 500,
                                  "paymentType": "INVALID"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid JSON or enum value"));
    }

    @Test
    void shouldReturn404WhenTransactionNotFound() throws Exception {

        when(transactionService.findById(1L))
                .thenThrow(new ExceptionTransactionNotFound(1L));

        mockMvc.perform(get("/transactions/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Transaction 1 not found"));
    }
}
