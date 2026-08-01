package com.realestate.erp.mapper;

/**
 * Generic MapStruct-style contract for entity &lt;-&gt; DTO mapping.
 *
 * @param <E> entity type
 * @param <D> DTO type
 */
public interface EntityMapper<E, D> {

    D toDto(E entity);

    E toEntity(D dto);

    void updateEntityFromDto(D dto, E entity);
}
