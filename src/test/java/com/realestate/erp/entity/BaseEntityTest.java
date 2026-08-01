package com.realestate.erp.entity;

import com.realestate.erp.enums.CompanyStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BaseEntityTest {

    @Test
    void softDeleteSetsAuditFieldsAndDeactivates() {
        Company company = new Company();
        company.setCompanyCode("ACME");
        company.setCompanyName("Acme Realty");
        company.setStatus(CompanyStatus.ACTIVE);
        company.onPrePersist();

        assertThat(company.getPublicId()).isNotNull();

        company.softDelete("admin");

        assertThat(company.isDeleted()).isTrue();
        assertThat(company.getDeletedAt()).isNotNull();
        assertThat(company.getDeletedBy()).isEqualTo("admin");
        assertThat(company.isActive()).isFalse();
    }

    @Test
    void restoreClearsSoftDelete() {
        Company company = new Company();
        company.softDelete("admin");
        company.restore();

        assertThat(company.isDeleted()).isFalse();
        assertThat(company.getDeletedAt()).isNull();
        assertThat(company.getDeletedBy()).isNull();
        assertThat(company.isActive()).isTrue();
    }

    @Test
    void publicIdIsUuidNotLong() {
        Company company = new Company();
        company.onPrePersist();
        assertThat(company.getPublicId()).isInstanceOf(UUID.class);
        assertThat(company.getId()).isNull();
    }
}
