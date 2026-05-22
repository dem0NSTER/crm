package com.crm.controller;

import com.crm.exceptions.ExceptionInvalidPeriod;
import com.crm.model.dto.analytics.SellerAnalyticsResponse;
import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.enums.PaymentType;
import com.crm.service.AnalyticsService;
import com.crm.service.SellerService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SellerController.class)
class SellerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SellerService sellerService;

    @MockitoBean
    private AnalyticsService analyticsService;

    @MockitoBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnSellerById() throws Exception {

        SellerResponse seller = new SellerResponse(
                1L,
                "John",
                "telegram",
                LocalDateTime.now()
        );

        when(sellerService.findById(1L)).thenReturn(seller);

        mockMvc.perform(get("/sellers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.contactInfo").value("telegram"));
    }

    @Test
    void shouldReturn400ForInvalidId() throws Exception {

        mockMvc.perform(get("/sellers/-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreateSellerWithInvalidBody() throws Exception {

        SellerRequest request = new SellerRequest(
                "",
                ""
        );

        mockMvc.perform(post("/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnSellerTransactions() throws Exception {

        TransactionResponse transaction = new TransactionResponse(
                1L,
                1L,
                BigDecimal.valueOf(500),
                PaymentType.CASH,
                LocalDateTime.now()
        );

        when(transactionService.findBySellerId(1L))
                .thenReturn(List.of(transaction));

        mockMvc.perform(get("/sellers/1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].Id").value(1))
                .andExpect(jsonPath("$[0].sellerId").value(1))
                .andExpect(jsonPath("$[0].amount").value(500))
                .andExpect(jsonPath("$[0].paymentType").value("CASH"));
    }

    // Analytics
    @Test
    void shouldReturnTopSeller() throws Exception {
        SellerAnalyticsResponse response =
                new SellerAnalyticsResponse(1L, "John", BigDecimal.valueOf(1000));

        when(analyticsService.getTopSellerByPeriod(any()))
                .thenReturn(response);

        mockMvc.perform(get("/sellers/top-seller")
                        .param("period", "MONTH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void shouldReturn400ForInvalidEnum() throws Exception {
        mockMvc.perform(get("/sellers/top-seller")
                        .param("periodType", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenInvalidPeriod() throws Exception {
        when(analyticsService.getTopSellerByPeriod(any()))
                .thenThrow(new ExceptionInvalidPeriod("bad period"));

        mockMvc.perform(get("/sellers/top-seller")
                        .param("periodType", "MONTH"))
                .andExpect(status().isBadRequest());

    }
}
