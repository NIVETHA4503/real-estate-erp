package com.realestate.erp.controller;

import com.realestate.erp.constants.ApiConstants;
import com.realestate.erp.constants.MessageConstants;
import com.realestate.erp.dto.CompanyRequestDto;
import com.realestate.erp.dto.CompanyResponseDto;
import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.enums.SortDirection;
import com.realestate.erp.response.ApiResponse;
import com.realestate.erp.response.PageResponse;
import com.realestate.erp.service.CompanyService;
import com.realestate.erp.validation.ValidationGroups;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Companies", description = "Multi-tenant company (SaaS customer) management")
@Validated
@RestController
@RequestMapping(ApiConstants.API_V1 + "/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @Operation(summary = "Create company")
    @PostMapping
    public ResponseEntity<ApiResponse<CompanyResponseDto>> create(
            @Validated(ValidationGroups.Create.class) @RequestBody CompanyRequestDto request) {
        CompanyResponseDto created = companyService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(MessageConstants.CREATED, created));
    }

    @Operation(summary = "Update company")
    @PutMapping("/{publicId}")
    public ResponseEntity<ApiResponse<CompanyResponseDto>> update(
            @PathVariable UUID publicId,
            @Validated(ValidationGroups.Update.class) @RequestBody CompanyRequestDto request) {
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.UPDATED, companyService.update(publicId, request)));
    }

    @Operation(summary = "Get company by public id")
    @GetMapping("/{publicId}")
    public ResponseEntity<ApiResponse<CompanyResponseDto>> get(@PathVariable UUID publicId) {
        return ResponseEntity.ok(ApiResponse.success(companyService.getByPublicId(publicId)));
    }

    @Operation(summary = "List companies")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CompanyResponseDto>>> list(
            @RequestParam(required = false) @Min(0) Integer page,
            @RequestParam(required = false) @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) SortDirection sortDirection) {
        PageRequestDto pageRequest = new PageRequestDto(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(ApiResponse.success(companyService.findAll(pageRequest)));
    }

    @Operation(summary = "Soft-delete company")
    @DeleteMapping("/{publicId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID publicId) {
        companyService.delete(publicId);
        return ResponseEntity.ok(ApiResponse.success(MessageConstants.DELETED, null));
    }
}
