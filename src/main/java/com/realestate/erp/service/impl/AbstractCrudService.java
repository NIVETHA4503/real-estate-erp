package com.realestate.erp.service.impl;

import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.entity.BaseEntity;
import com.realestate.erp.events.DomainEventPublisher;
import com.realestate.erp.events.payload.EntityLifecycleEvent;
import com.realestate.erp.exception.ResourceNotFoundException;
import com.realestate.erp.mapper.EntityMapper;
import com.realestate.erp.repository.BaseRepository;
import com.realestate.erp.response.PageResponse;
import com.realestate.erp.service.CrudService;
import com.realestate.erp.specification.BaseSpecification;
import com.realestate.erp.tenant.TenantContextHolder;
import com.realestate.erp.util.PaginationUtils;
import com.realestate.erp.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Generic CRUD use-case template. Business modules extend and supply mapper + module name.
 */
@RequiredArgsConstructor
public abstract class AbstractCrudService<E extends BaseEntity, D> implements CrudService<D> {

    private final BaseRepository<E> repository;
    private final EntityMapper<E, D> mapper;
    private final DomainEventPublisher eventPublisher;

    protected abstract String moduleName();

    protected abstract String entityName();

    protected Specification<E> defaultSpecification() {
        Specification<E> spec = BaseSpecification.activeAndNotDeleted();
        Long companyId = TenantContextHolder.getCompanyId();
        if (companyId != null) {
            spec = spec.and(BaseSpecification.belongsToCompany(companyId));
        }
        return spec;
    }

    protected void beforeCreate(E entity, D request) {
        // hook
    }

    protected void beforeUpdate(E entity, D request) {
        // hook
    }

    protected String toAuditPayload(D dto) {
        return dto == null ? null : dto.toString();
    }

    @Override
    @Transactional
    public D create(D request) {
        E entity = mapper.toEntity(request);
        beforeCreate(entity, request);
        E saved = repository.save(entity);
        eventPublisher.publish(EntityLifecycleEvent.created(
                moduleName(),
                entityName(),
                saved.getPublicId(),
                saved.getCompany() == null ? TenantContextHolder.getCompanyId() : saved.getCompany().getId(),
                toAuditPayload(request),
                SecurityUtils.getCurrentUsername()));
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public D update(UUID publicId, D request) {
        E entity = getEntity(publicId);
        String oldValue = toAuditPayload(mapper.toDto(entity));
        beforeUpdate(entity, request);
        mapper.updateEntityFromDto(request, entity);
        E saved = repository.save(entity);
        eventPublisher.publish(EntityLifecycleEvent.updated(
                moduleName(),
                entityName(),
                saved.getPublicId(),
                saved.getCompany() == null ? null : saved.getCompany().getId(),
                oldValue,
                toAuditPayload(request),
                SecurityUtils.getCurrentUsername()));
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public D getByPublicId(UUID publicId) {
        return mapper.toDto(getEntity(publicId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<D> findAll(PageRequestDto pageRequest) {
        Page<E> page = repository.findAll(defaultSpecification(), PaginationUtils.toPageable(pageRequest));
        return PageResponse.from(page.map(mapper::toDto));
    }

    @Override
    @Transactional
    public void delete(UUID publicId) {
        E entity = getEntity(publicId);
        String oldValue = toAuditPayload(mapper.toDto(entity));
        entity.softDelete(SecurityUtils.getCurrentUsername());
        repository.save(entity);
        eventPublisher.publish(EntityLifecycleEvent.deleted(
                moduleName(),
                entityName(),
                entity.getPublicId(),
                entity.getCompany() == null ? null : entity.getCompany().getId(),
                oldValue,
                SecurityUtils.getCurrentUsername()));
    }

    protected E getEntity(UUID publicId) {
        return repository.findByPublicIdAndDeletedAtIsNull(publicId)
                .orElseThrow(() -> new ResourceNotFoundException(entityName(), publicId));
    }
}
