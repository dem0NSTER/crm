package com.crm.service;

import com.crm.exceptions.ExceptionInvalidPeriod;
import com.crm.exceptions.ExceptionNoTransactionsFound;
import com.crm.exceptions.ExceptionSellerNotFound;
import com.crm.model.dto.analytics.BestPeriodResponse;
import com.crm.model.dto.analytics.SellerAnalyticsResponse;
import com.crm.model.enums.PeriodType;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import com.crm.repository.projections.SellerTotalProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    void shouldReturnTopSellerByPeriod() {
        when(transactionRepository.findSellerTotalsByPeriod(any(), any()))
                .thenReturn(List.of(projection(1L, "John", BigDecimal.valueOf(1000))));
        SellerAnalyticsResponse result =
                analyticsService.getTopSellerByPeriod(PeriodType.MONTH);
        assertThat(result.sellerId()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("John");
        assertThat(result.totalAmount())
                .isEqualByComparingTo(BigDecimal.valueOf(1000));
    }

    @Test
    void shouldUseStartOfCurrentMonthForMonthlyTopSeller() {
        when(transactionRepository.findSellerTotalsByPeriod(any(), any()))
                .thenReturn(List.of(projection(1L, "John", BigDecimal.valueOf(1000))));

        analyticsService.getTopSellerByPeriod(PeriodType.MONTH);
        ArgumentCaptor<LocalDateTime> fromCaptor =
                ArgumentCaptor.forClass(LocalDateTime.class);

        verify(transactionRepository)
                .findSellerTotalsByPeriod(fromCaptor.capture(), any());

        LocalDate today = LocalDate.now();
        assertThat(fromCaptor.getValue())
                .isEqualTo(today.withDayOfMonth(1).atStartOfDay());
    }

    @Test
    void shouldThrowWhenTopSellerNotFound() {
        when(transactionRepository.findSellerTotalsByPeriod(any(), any()))
                .thenReturn(List.of());

        assertThatThrownBy(() ->
                analyticsService.getTopSellerByPeriod(PeriodType.MONTH)
        ).isInstanceOf(ExceptionNoTransactionsFound.class);
    }

    @Test
    void shouldRejectInvalidCustomPeriod() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 10, 10, 0);
        LocalDateTime to = LocalDateTime.of(2026, 1, 10, 10, 0);

        assertThatThrownBy(() ->
                analyticsService.getSellerWithSumBellowThatValue(
                        BigDecimal.valueOf(500), from, to
                )
        ).isInstanceOf(ExceptionInvalidPeriod.class);
    }

    @Test
    void shouldReturnSellersBelowTotalAmountForCustomPeriod() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 1, 31, 23, 59);

        when(transactionRepository.findSellerTotalsBelowAmount(
                from, to, BigDecimal.valueOf(500)))
                .thenReturn(List.of(projection(1L, "John", BigDecimal.valueOf(300))));

        List<SellerAnalyticsResponse> result =
                analyticsService.getSellerWithSumBellowThatValue(
                        BigDecimal.valueOf(500),
                        from,
                        to
                );

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().sellerId()).isEqualTo(1L);
        assertThat(result.getFirst().name()).isEqualTo("John");
    }

    @Test
    void shouldReturnSingleTransactionAsBestPeriod() {
        when(sellerRepository.existsByIdAndDeletedAtIsNull(1L)).thenReturn(true);
        LocalDateTime date = LocalDateTime.of(2026, 1, 10, 10, 0);

        when(transactionRepository.findTransactionDatesBySellerId(1L))
                .thenReturn(List.of(date));

        BestPeriodResponse result =
                analyticsService.getBestPeriodForSeller(1L, 10);

        assertThat(result.from()).isEqualTo(date);
        assertThat(result.to()).isEqualTo(date);
        assertThat(result.transactionCount()).isEqualTo(1);
    }

    @Test
    void shouldFindBestPeriodForSellerUsingSlidingWindow() {
        when(sellerRepository.existsByIdAndDeletedAtIsNull(1L)).thenReturn(true);

        LocalDateTime first = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime second = LocalDateTime.of(2026, 1, 3, 10, 0);
        LocalDateTime third = LocalDateTime.of(2026, 1, 5, 10, 0);
        LocalDateTime fourth = LocalDateTime.of(2026, 1, 20, 10, 0);

        when(transactionRepository.findTransactionDatesBySellerId(1L))
                .thenReturn(List.of(first, second, third, fourth));

        BestPeriodResponse result =
                analyticsService.getBestPeriodForSeller(1L, 5);

        assertThat(result.from()).isEqualTo(first);
        assertThat(result.to()).isEqualTo(third);
        assertThat(result.transactionCount()).isEqualTo(3);
    }

    @Test
    void shouldThrowWhenSellerHasNoTransactionsForBestPeriod() {
        when(sellerRepository.existsByIdAndDeletedAtIsNull(1L)).thenReturn(true);

        when(transactionRepository.findTransactionDatesBySellerId(1L))
                .thenReturn(List.of());

        assertThatThrownBy(() ->
                analyticsService.getBestPeriodForSeller(1L, 10)
        ).isInstanceOf(ExceptionNoTransactionsFound.class);
    }

    @Test
    void shouldThrowWhenSellerIsDeletedForBestPeriod() {
        when(sellerRepository.existsByIdAndDeletedAtIsNull(1L)).thenReturn(false);

        assertThatThrownBy(() ->
                analyticsService.getBestPeriodForSeller(1L, 10)
        ).isInstanceOf(ExceptionSellerNotFound.class);
    }

    private SellerTotalProjection projection(Long id, String name, BigDecimal totalAmount) {
        return new SellerTotalProjection() {
            public Long getId() {
                return id;
            }

            public String getName() {
                return name;
            }

            public BigDecimal getTotalAmount() {
                return totalAmount;
            }
        };
    }
}
