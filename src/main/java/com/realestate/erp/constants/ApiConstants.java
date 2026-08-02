package com.realestate.erp.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiConstants {

    public static final String API_V1 = "/v1";
    public static final String HEALTH = "/health";
    public static final String AUTH = "/auth";
    public static final String ACTUATOR = "/actuator";
    public static final String SWAGGER_UI = "/swagger-ui";
    public static final String API_DOCS = "/v3/api-docs";

    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String HEADER_TENANT_ID = "X-Tenant-Id";

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String DEFAULT_SORT_FIELD = "createdDate";
    public static final String DEFAULT_SORT_DIRECTION = "desc";
}
