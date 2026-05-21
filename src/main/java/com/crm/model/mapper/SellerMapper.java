package com.crm.model.mapper;

import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.entity.Seller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class SellerMapper {
    public static Seller DtoToEntity(SellerRequest seller) {
        Seller resultSeller = new Seller();

        resultSeller.setContactInfo(seller.contactInfo());
        resultSeller.setName(seller.name());
        resultSeller.setRegistrationDate(LocalDateTime.now());

        return resultSeller;
    }

    public static SellerResponse EntityToDto(Seller seller) {
        return new SellerResponse(
                seller.getId(),
                seller.getName(),
                seller.getContactInfo(),
                seller.getRegistrationDate()
        );
    }

    public static List<SellerResponse> EntityToDto(List<Seller> seller) {
        List<SellerResponse> response = new ArrayList<>();

        for (Seller item : seller) {
            response.add(EntityToDto(item));
        }

        return response;
    }
}
