package com.realestate.erp.dto;

import com.realestate.erp.enums.CompanyStatus;
import com.realestate.erp.enums.SubscriptionPlan;
import com.realestate.erp.validation.ValidationGroups;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CompanyRequestDto(
        @NotBlank(groups = {ValidationGroups.Create.class, ValidationGroups.Update.class})
        @Size(max = 50)
        String companyCode,

        @NotBlank(groups = {ValidationGroups.Create.class, ValidationGroups.Update.class})
        @Size(max = 200)
        String companyName,

        @Size(max = 30)
        String gstNumber,

        @Size(max = 20)
        String panNumber,

        @Email
        @Size(max = 150)
        String email,

        @Size(max = 20)
        String mobile,

        @Size(max = 200)
        String website,

        @Size(max = 500)
        String address,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String state,

        @Size(max = 100)
        String country,

        @Size(max = 20)
        String pincode,

        @Size(max = 50)
        String timezone,

        @Size(max = 10)
        String currency,

        SubscriptionPlan subscriptionPlan,

        LocalDate subscriptionStartDate,

        LocalDate subscriptionEndDate,

        @NotNull(groups = ValidationGroups.Update.class)
        CompanyStatus status
) {
}
