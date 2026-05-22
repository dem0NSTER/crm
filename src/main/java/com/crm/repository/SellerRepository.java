package com.crm.repository;

import com.crm.model.entity.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SellerRepository extends JpaRepository<Seller, Long> {
    @Query("SELECT s FROM Seller s WHERE s.deletedAt IS NULL")
    List<Seller> findAllByDeletedAtIsNull();

    @Query("SELECT s FROM Seller s WHERE s.deletedAt IS NULL AND s.id = :sellerId")
    Optional<Seller> findByIdAndDeletedAtIsNull(
            @Param("sellerId") Long sellerId
    );

    @Query("SELECT COUNT(s) > 0 FROM Seller s WHERE s.deletedAt IS NULL AND s.id = :sellerId")
    boolean existsByIdAndDeletedAtIsNull(
            @Param("sellerId") Long sellerId
    );
}
