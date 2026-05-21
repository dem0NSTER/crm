package com.crm.model.mapper;

import com.crm.model.dto.analytics.SellerAnalyticsResponse;
import com.crm.model.dto.seller.SellerRequest;
import com.crm.model.dto.seller.SellerResponse;
import com.crm.model.entity.Seller;
import com.crm.repository.projections.SellerTotalProjection;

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

    public static SellerAnalyticsResponse projectionToDto(SellerTotalProjection projection) {
        return new SellerAnalyticsResponse(
                projection.getId(),
                projection.getName(),
                projection.getTotalAmount()
        );
    }

    public static List<SellerAnalyticsResponse> projectionToDto(List<SellerTotalProjection> projections) {
        List<SellerAnalyticsResponse> response = new ArrayList<>();

        for (SellerTotalProjection item : projections) {
            response.add(projectionToDto(item));
        }

        return response;
    }
}
