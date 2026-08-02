package com.realestate.erp.security;

import com.realestate.erp.config.AppProperties;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        AppProperties properties = new AppProperties(
                "Real Estate ERP",
                "1.0.0",
                "UTC",
                new AppProperties.Cors(null, null, null, true, 3600),
                new AppProperties.Security(
                        new AppProperties.Security.Jwt(
                                "change-me-in-production-use-at-least-256-bit-secret-key",
                                900_000L,
                                604_800_000L,
                                "real-estate-erp",
                                "real-estate-erp-api"),
                        new AppProperties.Security.RateLimit(20, 60_000L)),
                new AppProperties.Pagination(0, 20, 100),
                new AppProperties.Storage("./storage"));
        jwtTokenProvider = new JwtTokenProvider(new JwtProperties(properties));
        jwtTokenProvider.initSigningKey();
    }

    @Test
    void generatesAndParsesAccessToken() {
        AuthenticatedUser user = AuthenticatedUser.builder()
                .userId(1L)
                .userPublicId(UUID.randomUUID())
                .companyId(2L)
                .companyPublicId(UUID.randomUUID())
                .companyCode("DEMO001")
                .username("admin")
                .email("admin@demo.com")
                .password("")
                .active(true)
                .locked(false)
                .authorities(Set.of(new SimpleGrantedAuthority("ROLE_COMPANY_ADMIN")))
                .build();

        String token = jwtTokenProvider.generateAccessToken(user);
        var claims = jwtTokenProvider.parseClaims(token);

        assertThat(jwtTokenProvider.isAccessToken(claims)).isTrue();
        assertThat(jwtTokenProvider.getUserPublicId(claims)).isEqualTo(user.getUserPublicId());
        assertThat(jwtTokenProvider.getCompanyPublicId(claims)).isEqualTo(user.getCompanyPublicId());
        assertThat(claims.getSubject()).isEqualTo("admin");
        assertThat(claims.getAudience()).contains("real-estate-erp-api");
    }
}
