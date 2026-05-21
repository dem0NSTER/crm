package com.crm.repository.projections;

import java.math.BigDecimal;

public interface SellerTotalProjection {

    Long getId();

    String getName();

    BigDecimal getTotalAmount();

}