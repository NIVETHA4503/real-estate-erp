package com.realestate.erp.tenant;

import java.util.UUID;

/**
 * Current request tenant (company) context.
 */
public record TenantContext(
        Long companyId,
        UUID companyPublicId,
        String companyCode
) {
}
