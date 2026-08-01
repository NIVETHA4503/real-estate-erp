package com.realestate.erp.mapper;

import com.realestate.erp.dto.CompanyRequestDto;
import com.realestate.erp.dto.CompanyResponseDto;
import com.realestate.erp.entity.Company;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CompanyMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", expression = "java(request.status() == null ? com.realestate.erp.enums.CompanyStatus.TRIAL : request.status())")
    @Mapping(target = "subscriptionPlan", expression = "java(request.subscriptionPlan() == null ? com.realestate.erp.enums.SubscriptionPlan.FREE : request.subscriptionPlan())")
    @Mapping(target = "timezone", expression = "java(request.timezone() == null || request.timezone().isBlank() ? \"UTC\" : request.timezone())")
    @Mapping(target = "currency", expression = "java(request.currency() == null || request.currency().isBlank() ? \"INR\" : request.currency())")
    Company toEntity(CompanyRequestDto request);

    CompanyResponseDto toDto(Company entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CompanyRequestDto request, @MappingTarget Company entity);
}
