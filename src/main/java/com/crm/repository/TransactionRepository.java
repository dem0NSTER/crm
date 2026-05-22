package com.crm.repository;

import com.crm.model.entity.Transaction;
import com.crm.repository.projections.SellerTotalProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySellerId(Long sellerId);

    @Query("""
             SELECT t.seller.id AS id,
                    t.seller.name AS name,
                    SUM(t.amount) AS totalAmount
             FROM Transaction t
             WHERE t.seller.deletedAt IS NULL AND
                   t.transactionDate BETWEEN :from AND :to
             GROUP BY t.seller.id, t.seller.name
             ORDER BY SUM(t.amount) DESC
            """)
    List<SellerTotalProjection> findSellerTotalsByPeriod(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
            SELECT t.seller.id AS id,
                   t.seller.name AS name,
                   SUM(t.amount) AS totalAmount
            FROM Transaction t
            WHERE t.seller.deletedAt IS NULL AND
                  t.transactionDate BETWEEN :from AND :to
            GROUP BY t.seller.id, t.seller.name
            HAVING SUM(t.amount) < :amount
            """)
    List<SellerTotalProjection> findSellerTotalsBelowAmount(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("amount") BigDecimal amount
    );

    @Query("""
            SELECT t.transactionDate
            FROM Transaction t
            WHERE t.seller.deletedAt IS NULL AND
                  t.seller.id = :sellerId
            ORDER BY t.transactionDate asc
            """)
    List<LocalDateTime> findTransactionDatesBySellerId(
            @Param("sellerId") Long sellerId
    );
}
