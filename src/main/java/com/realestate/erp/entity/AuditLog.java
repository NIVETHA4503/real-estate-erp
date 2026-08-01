package com.realestate.erp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Platform audit trail entity mapped to the foundation {@code audit_log} table.
 * Not a business module — supports the audit framework.
 */
@Getter
@Setter
@Entity
@Table(name = "audit_log")
public class AuditLog extends BaseEntity {

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "resource", nullable = false, length = 150)
    private String resource;

    @Column(name = "actor", nullable = false, length = 100)
    private String actor;

    @Column(name = "details")
    private String details;

    @Column(name = "metadata_json")
    private String metadataJson;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt = Instant.now();
}
