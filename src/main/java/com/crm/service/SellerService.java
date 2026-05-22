package com.crm.service;

import com.crm.exceptions.ExceptionSellerNotFound;
import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.dto.seller.SellerUpdateRequest;
import com.crm.model.entity.Seller;
import com.crm.model.mapper.SellerMapper;
import com.crm.repository.SellerRepository;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SellerService {
    private final SellerRepository sellerRepository;

    @Transactional
    public SellerResponse CreateSeller(SellerRequest sellerRequest) {
        Seller sellerToSave = SellerMapper.DtoToEntity(sellerRequest);
        Seller seller = sellerRepository.save(sellerToSave);
        return SellerMapper.EntityToDto(seller);
    }

    @Transactional(readOnly = true)
    public List<SellerResponse> findAll() {
        List<Seller> sellers = sellerRepository.findAllByDeletedAtIsNull();
        return SellerMapper.EntityToDto(sellers);
    }

    @Transactional(readOnly = true)
    public SellerResponse findById(Long id) {
        Seller seller = sellerRepository
                .findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ExceptionSellerNotFound(id));
        return SellerMapper.EntityToDto(seller);
    }

    @Transactional
    public SellerResponse update(Long id, @Nonnull SellerUpdateRequest sellerRequest) {
        Seller sellerToUpdate = sellerRepository
                .findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ExceptionSellerNotFound(id));

        if (sellerRequest.name() != null) {
            sellerToUpdate.setName(sellerRequest.name());
        }

        if (sellerRequest.contactInf() != null) {
            sellerToUpdate.setContactInfo(sellerRequest.contactInf());
        }

        Seller seller = sellerRepository.save(sellerToUpdate);

        return SellerMapper.EntityToDto(seller);

    }

    @Transactional
    public void delete(Long id) {
        Seller seller = sellerRepository
                .findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ExceptionSellerNotFound(id));

        seller.delete();
        sellerRepository.save(seller);
    }
}
