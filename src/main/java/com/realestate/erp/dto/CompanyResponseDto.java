package com.realestate.erp.dto;

import com.realestate.erp.enums.CompanyStatus;
import com.realestate.erp.enums.SubscriptionPlan;

import java.time.LocalDate;
import java.util.UUID;

public record CompanyResponseDto(
        UUID publicId,
        String companyCode,
        String companyName,
        String gstNumber,
        String panNumber,
        String email,
        String mobile,
        String website,
        String address,
        String city,
        String state,
        String country,
        String pincode,
        String timezone,
        String currency,
        SubscriptionPlan subscriptionPlan,
        LocalDate subscriptionStartDate,
        LocalDate subscriptionEndDate,
        CompanyStatus status,
        boolean active
) {
}
