package com.realestate.erp.entity;

import com.realestate.erp.enums.LookupCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Generic lookup master (Gender, Document Type, Payment Mode, etc.).
 */
@Getter
@Setter
@Entity
@Table(name = "lookup_value")
public class LookupValue extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private LookupCategory category;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "system_defined", nullable = false)
    private boolean systemDefined = false;
}
