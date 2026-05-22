package com.crm.repository;

import com.crm.model.entity.Seller;
import com.crm.model.entity.Transaction;
import com.crm.model.enums.PaymentType;
import com.crm.repository.projections.SellerTotalProjection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldFindTransactionsBySellerId() {
        Seller firstSeller = persistSeller("John");
        Seller secondSeller = persistSeller("Kate");

        Transaction firstTransaction = persistTransaction(
                firstSeller,
                BigDecimal.valueOf(100),
                LocalDateTime.of(2026, 1, 10, 10, 0)
        );
        Transaction secondTransaction = persistTransaction(
                firstSeller,
                BigDecimal.valueOf(200),
                LocalDateTime.of(2026, 1, 11, 10, 0)
        );
        persistTransaction(
                secondSeller,
                BigDecimal.valueOf(300),
                LocalDateTime.of(2026, 1, 12, 10, 0)
        );

        entityManager.flush();
        entityManager.clear();

        List<Transaction> result = transactionRepository.findBySellerId(firstSeller.getId());

        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactlyInAnyOrder(firstTransaction.getId(), secondTransaction.getId());
    }

    @Test
    void shouldFindSellerTotalsByPeriodOrderedByTotalAmountDesc() {
        Seller firstSeller = persistSeller("John");
        Seller secondSeller = persistSeller("Kate");
        Seller deletedSeller = persistDeletedSeller("Deleted");

        persistTransaction(
                firstSeller,
                BigDecimal.valueOf(100),
                LocalDateTime.of(2026, 1, 10, 10, 0)
        );
        persistTransaction(
                firstSeller,
                BigDecimal.valueOf(200),
                LocalDateTime.of(2026, 1, 11, 10, 0)
        );
        persistTransaction(
                secondSeller,
                BigDecimal.valueOf(500),
                LocalDateTime.of(2026, 1, 12, 10, 0)
        );
        persistTransaction(
                firstSeller,
                BigDecimal.valueOf(1000),
                LocalDateTime.of(2025, 12, 31, 10, 0)
        );
        persistTransaction(
                deletedSeller,
                BigDecimal.valueOf(2000),
                LocalDateTime.of(2026, 1, 13, 10, 0)
        );

        entityManager.flush();
        entityManager.clear();

        List<SellerTotalProjection> result = transactionRepository.findSellerTotalsByPeriod(
                LocalDateTime.of(2026, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 31, 23, 59)
        );

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(secondSeller.getId());
        assertThat(result.get(0).getName()).isEqualTo("Kate");
        assertThat(result.get(0).getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(500));
        assertThat(result.get(1).getId()).isEqualTo(firstSeller.getId());
        assertThat(result.get(1).getName()).isEqualTo("John");
        assertThat(result.get(1).getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(300));
    }

    @Test
    void shouldFindSellerTotalsBelowAmount() {
        Seller firstSeller = persistSeller("John");
        Seller secondSeller = persistSeller("Kate");
        Seller thirdSeller = persistSeller("Alex");
        Seller deletedSeller = persistDeletedSeller("Deleted");

        persistTransaction(
                firstSeller,
                BigDecimal.valueOf(100),
                LocalDateTime.of(2026, 1, 10, 10, 0)
        );
        persistTransaction(
                firstSeller,
                BigDecimal.valueOf(200),
                LocalDateTime.of(2026, 1, 11, 10, 0)
        );
        persistTransaction(
                secondSeller,
                BigDecimal.valueOf(500),
                LocalDateTime.of(2026, 1, 12, 10, 0)
        );
        persistTransaction(
                thirdSeller,
                BigDecimal.valueOf(50),
                LocalDateTime.of(2025, 12, 31, 10, 0)
        );
        persistTransaction(
                deletedSeller,
                BigDecimal.valueOf(100),
                LocalDateTime.of(2026, 1, 13, 10, 0)
        );

        entityManager.flush();
        entityManager.clear();

        List<SellerTotalProjection> result = transactionRepository.findSellerTotalsBelowAmount(
                LocalDateTime.of(2026, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 31, 23, 59),
                BigDecimal.valueOf(400)
        );

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo(firstSeller.getId());
        assertThat(result.getFirst().getName()).isEqualTo("John");
        assertThat(result.getFirst().getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(300));
    }

    @Test
    void shouldFindTransactionDatesBySellerIdOrderedAsc() {
        Seller firstSeller = persistSeller("John");
        Seller secondSeller = persistSeller("Kate");

        LocalDateTime laterDate = LocalDateTime.of(2026, 1, 12, 10, 0);
        LocalDateTime earlierDate = LocalDateTime.of(2026, 1, 10, 10, 0);
        LocalDateTime middleDate = LocalDateTime.of(2026, 1, 11, 10, 0);

        persistTransaction(firstSeller, BigDecimal.valueOf(100), laterDate);
        persistTransaction(firstSeller, BigDecimal.valueOf(200), earlierDate);
        persistTransaction(firstSeller, BigDecimal.valueOf(300), middleDate);
        persistTransaction(secondSeller, BigDecimal.valueOf(400), LocalDateTime.of(2026, 1, 9, 10, 0));

        entityManager.flush();
        entityManager.clear();

        List<LocalDateTime> result = transactionRepository.findTransactionDatesBySellerId(firstSeller.getId());

        assertThat(result).containsExactly(earlierDate, middleDate, laterDate);
    }

    @Test
    void shouldNotFindTransactionDatesForDeletedSeller() {
        Seller deletedSeller = persistDeletedSeller("Deleted");

        persistTransaction(
                deletedSeller,
                BigDecimal.valueOf(100),
                LocalDateTime.of(2026, 1, 10, 10, 0)
        );

        entityManager.flush();
        entityManager.clear();

        List<LocalDateTime> result = transactionRepository.findTransactionDatesBySellerId(deletedSeller.getId());

        assertThat(result).isEmpty();
    }

    private Seller persistSeller(String name) {
        Seller seller = new Seller();
        seller.setName(name);
        seller.setContactInfo(name.toLowerCase() + "@example.com");
        seller.setRegistrationDate(LocalDateTime.of(2026, 1, 1, 10, 0));
        return entityManager.persist(seller);
    }

    private Seller persistDeletedSeller(String name) {
        Seller seller = persistSeller(name);
        seller.setDeletedAt(LocalDateTime.of(2026, 1, 15, 10, 0));
        return seller;
    }

    private Transaction persistTransaction(
            Seller seller,
            BigDecimal amount,
            LocalDateTime transactionDate
    ) {
        Transaction transaction = new Transaction();
        transaction.setSeller(seller);
        transaction.setAmount(amount);
        transaction.setPaymentType(PaymentType.CASH);
        transaction.setTransactionDate(transactionDate);
        return entityManager.persist(transaction);
    }
}
