package com.realestate.erp.service;

import com.realestate.erp.dto.PageRequestDto;
import com.realestate.erp.response.PageResponse;

import java.util.UUID;

/**
 * Generic CRUD contract keyed by public UUID (never expose internal Long ids).
 *
 * @param <D> DTO type returned/accepted by the API layer
 */
public interface CrudService<D> {

    D create(D request);

    D update(UUID publicId, D request);

    D getByPublicId(UUID publicId);

    PageResponse<D> findAll(PageRequestDto pageRequest);

    void delete(UUID publicId);
}
