package com.realestate.erp.tenant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantContextHolder {

    private static final ThreadLocal<TenantContext> CONTEXT = new ThreadLocal<>();

    public static void set(TenantContext context) {
        CONTEXT.set(context);
    }

    public static TenantContext get() {
        return CONTEXT.get();
    }

    public static Long getCompanyId() {
        TenantContext context = CONTEXT.get();
        return context == null ? null : context.companyId();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
