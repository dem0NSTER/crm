package com.crm.service;

import com.crm.exceptions.ExceptionInvalidPeriod;
import com.crm.exceptions.ExceptionNoTransactionsFound;
import com.crm.exceptions.ExceptionSellerNotFound;
import com.crm.model.dto.analytics.BestPeriodResponse;
import com.crm.model.dto.analytics.SellerAnalyticsResponse;
import com.crm.model.enums.PeriodType;
import com.crm.model.mapper.SellerMapper;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import com.crm.repository.projections.SellerTotalProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    final private TransactionRepository transactionRepository;
    final private SellerRepository sellerRepository;

    @Transactional(readOnly = true)
    public SellerAnalyticsResponse getTopSellerByPeriod(PeriodType periodType) {

        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = calculatePeriodFromDate(periodType);

        SellerTotalProjection seller = transactionRepository
                .findSellerTotalsByPeriod(from, to)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ExceptionNoTransactionsFound(from, to));

        return SellerMapper.projectionToDto(seller);
    }

    @Transactional(readOnly = true)
    public List<SellerAnalyticsResponse> getSellerWithSumBellowThatValue(
            BigDecimal value,
            LocalDateTime from,
            LocalDateTime to
    ) {
        if (!from.isBefore(to)) {
            throw new ExceptionInvalidPeriod("Invalid period: 'from' must be before 'to'. From:" + from + ", to:" + to);
        }

        List<SellerTotalProjection> sellers = transactionRepository.findSellerTotalsBelowAmount(from, to, value);
        return SellerMapper.projectionToDto(sellers);
    }

    @Transactional(readOnly = true)
    public List<SellerAnalyticsResponse> getSellerWithSumBellowThatValueByPeriod(
            BigDecimal value,
            PeriodType periodType
    ) {
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = calculatePeriodFromDate(periodType);

        List<SellerTotalProjection> sellers = transactionRepository.findSellerTotalsBelowAmount(from, to, value);
        return SellerMapper.projectionToDto(sellers);
    }

    @Transactional(readOnly = true)
    public BestPeriodResponse getBestPeriodForSeller(Long sellerId, int window) {
        if (!sellerRepository.existsByIdAndDeletedAtIsNull(sellerId)) {
            throw new ExceptionSellerNotFound(sellerId);
        }

        List<LocalDateTime> dates = transactionRepository
                .findTransactionDatesBySellerId(sellerId);

        if (dates.isEmpty()) {
            throw new ExceptionNoTransactionsFound();
        }

        if (dates.size() == 1) {
            LocalDateTime d = dates.getFirst();
            return new BestPeriodResponse(d, d, 1);
        }

        return findBestPeriod(dates, window);
    }

    private BestPeriodResponse findBestPeriod(List<LocalDateTime> dates, int windowDays) {

        int l = 0;
        int bestCount = 0;

        LocalDateTime bestStart = dates.getFirst();
        LocalDateTime bestEnd = dates.getFirst();

        for (int r = 0; r < dates.size(); r++) {

            while (ChronoUnit.DAYS.between(
                    dates.get(l).toLocalDate(),
                    dates.get(r).toLocalDate()
            ) >= windowDays) {
                l++;
            }

            int curCount = r - l + 1;

            if (curCount > bestCount) {
                bestCount = curCount;
                bestStart = dates.get(l);
                bestEnd = dates.get(r);
            }
        }

        return new BestPeriodResponse(bestStart, bestEnd, bestCount);
    }

    private LocalDateTime calculatePeriodFromDate(PeriodType periodType) {

        LocalDate now = LocalDate.now();

        return switch (periodType) {
            case DAY -> now.atStartOfDay();

            case MONTH -> now.withDayOfMonth(1).atStartOfDay();

            case YEAR -> now.withDayOfYear(1).atStartOfDay();

            case QUARTER -> {
                int month = now.getMonthValue();
                int startMonth = ((month - 1) / 3) * 3 + 1;
                yield LocalDate.of(now.getYear(), startMonth, 1).atStartOfDay();
            }
        };
    }
}
