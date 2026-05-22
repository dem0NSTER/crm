package com.crm.service;

import com.crm.exceptions.ExceptionSellerNotFound;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.seller.SellerUpdateRequest;
import com.crm.model.entity.Seller;
import com.crm.repository.SellerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private SellerService sellerService;

    @Test
    void shouldUpdateOnlyProvidedSellerFields() {
        Seller existingSeller = seller(1L, "John", "telegram");

        when(sellerRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(existingSeller));
        when(sellerRepository.save(existingSeller))
                .thenReturn(existingSeller);

        SellerResponse result = sellerService.update(
                1L,
                new SellerUpdateRequest("Kate", null)
        );

        assertThat(result.name()).isEqualTo("Kate");
        assertThat(result.contactInfo()).isEqualTo("telegram");
        verify(sellerRepository).save(existingSeller);
    }

    @Test
    void shouldThrowWhenUpdatingMissingSeller() {
        when(sellerRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                sellerService.update(1L, new SellerUpdateRequest("Kate", null))
        ).isInstanceOf(ExceptionSellerNotFound.class);
    }

    @Test
    void shouldSoftDeleteExistingSeller() {
        Seller existingSeller = seller(1L, "John", "telegram");

        when(sellerRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(existingSeller));
        when(sellerRepository.save(existingSeller))
                .thenReturn(existingSeller);

        sellerService.delete(1L);

        assertThat(existingSeller.getDeletedAt()).isNotNull();
        verify(sellerRepository).save(existingSeller);
    }

    @Test
    void shouldThrowAndNotSaveWhenSellerDoesNotExist() {
        when(sellerRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> sellerService.delete(1L))
                .isInstanceOf(ExceptionSellerNotFound.class);

        verify(sellerRepository, never()).save(org.mockito.ArgumentMatchers.any(Seller.class));
    }

    private Seller seller(Long id, String name, String contactInfo) {
        Seller seller = new Seller();
        seller.setId(id);
        seller.setName(name);
        seller.setContactInfo(contactInfo);
        seller.setRegistrationDate(LocalDateTime.of(2026, 1, 1, 10, 0));
        return seller;
    }
}
