package com.realestate.erp.service.impl;

import com.realestate.erp.dto.CompanyRequestDto;
import com.realestate.erp.dto.CompanyResponseDto;
import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.entity.Company;
import com.realestate.erp.events.DomainEventPublisher;
import com.realestate.erp.events.payload.EntityLifecycleEvent;
import com.realestate.erp.exception.DuplicateResourceException;
import com.realestate.erp.exception.ResourceNotFoundException;
import com.realestate.erp.mapper.CompanyMapper;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.response.PageResponse;
import com.realestate.erp.service.CompanyService;
import com.realestate.erp.specification.BaseSpecification;
import com.realestate.erp.util.PaginationUtils;
import com.realestate.erp.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;
    private final DomainEventPublisher eventPublisher;

    @Override
    @Transactional
    public CompanyResponseDto create(CompanyRequestDto request) {
        if (companyRepository.existsByCompanyCodeAndDeletedAtIsNull(request.companyCode())) {
            throw new DuplicateResourceException("Company", "companyCode", request.companyCode());
        }
        Company entity = companyMapper.toEntity(request);
        Company saved = companyRepository.save(entity);
        eventPublisher.publish(EntityLifecycleEvent.created(
                "TENANT", "Company", saved.getPublicId(), saved.getId(),
                request.companyCode(), SecurityUtils.getCurrentUsername()));
        return companyMapper.toDto(saved);
    }

    @Override
    @Transactional
    public CompanyResponseDto update(UUID publicId, CompanyRequestDto request) {
        Company entity = getEntity(publicId);
        if (!entity.getCompanyCode().equalsIgnoreCase(request.companyCode())
                && companyRepository.existsByCompanyCodeAndDeletedAtIsNull(request.companyCode())) {
            throw new DuplicateResourceException("Company", "companyCode", request.companyCode());
        }
        String oldValue = entity.getCompanyCode();
        companyMapper.updateEntity(request, entity);
        Company saved = companyRepository.save(entity);
        eventPublisher.publish(EntityLifecycleEvent.updated(
                "TENANT", "Company", saved.getPublicId(), saved.getId(),
                oldValue, request.companyCode(), SecurityUtils.getCurrentUsername()));
        return companyMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponseDto getByPublicId(UUID publicId) {
        Company entity = getEntity(publicId);
        assertTenantAccess(entity);
        return companyMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CompanyResponseDto> findAll(PageRequestDto pageRequest) {
        var spec = BaseSpecification.<Company>activeAndNotDeleted();
        Long tenantCompanyId = SecurityUtils.getCurrentCompanyId().orElse(null);
        boolean superAdmin = SecurityUtils.getCurrentUser()
                .map(user -> user.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority())))
                .orElse(false);
        if (tenantCompanyId != null && !superAdmin) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("id"), tenantCompanyId));
        }
        Page<Company> page = companyRepository.findAll(spec, PaginationUtils.toPageable(pageRequest));
        return PageResponse.from(page.map(companyMapper::toDto));
    }

    @Override
    @Transactional
    public void delete(UUID publicId) {
        Company entity = getEntity(publicId);
        entity.softDelete(SecurityUtils.getCurrentUsername());
        companyRepository.save(entity);
        eventPublisher.publish(EntityLifecycleEvent.deleted(
                "TENANT", "Company", entity.getPublicId(), entity.getId(),
                entity.getCompanyCode(), SecurityUtils.getCurrentUsername()));
    }

    private Company getEntity(UUID publicId) {
        return companyRepository.findByPublicIdAndDeletedAtIsNull(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", publicId));
    }

    private void assertTenantAccess(Company entity) {
        Long tenantCompanyId = SecurityUtils.getCurrentCompanyId().orElse(null);
        boolean superAdmin = SecurityUtils.getCurrentUser()
                .map(user -> user.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority())))
                .orElse(false);
        if (tenantCompanyId != null && !superAdmin && !tenantCompanyId.equals(entity.getId())) {
            throw new ResourceNotFoundException("Company", entity.getPublicId());
        }
    }
}
