package com.realestate.erp.service;

import com.realestate.erp.dto.CompanyRequestDto;
import com.realestate.erp.dto.CompanyResponseDto;
import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.response.PageResponse;

import java.util.UUID;

public interface CompanyService {

    CompanyResponseDto create(CompanyRequestDto request);

    CompanyResponseDto update(UUID publicId, CompanyRequestDto request);

    CompanyResponseDto getByPublicId(UUID publicId);

    PageResponse<CompanyResponseDto> findAll(PageRequestDto pageRequest);

    void delete(UUID publicId);
}
