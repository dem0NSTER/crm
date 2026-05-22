package com.crm.model.dto.seller;

import jakarta.validation.constraints.NotBlank;

public record SellerRequest(

        @NotBlank(message = "Name is required field")
        String name,

        @NotBlank(message = "Contact Info is required field")
        String contactInfo

) {
}