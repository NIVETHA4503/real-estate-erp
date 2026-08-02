package com.realestate.erp.service;

import com.realestate.erp.activity.ActivityLogService;
import com.realestate.erp.dto.auth.AuthTokenResponseDto;
import com.realestate.erp.dto.auth.LoginRequestDto;
import com.realestate.erp.entity.Company;
import com.realestate.erp.entity.Role;
import com.realestate.erp.entity.UserAccount;
import com.realestate.erp.enums.ErrorCode;
import com.realestate.erp.enums.UserStatus;
import com.realestate.erp.exception.BusinessException;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.repository.RefreshTokenRepository;
import com.realestate.erp.repository.UserAccountRepository;
import com.realestate.erp.security.JwtTokenProvider;
import com.realestate.erp.security.userdetails.AuthenticatedUser;
import com.realestate.erp.security.userdetails.CustomUserDetailsService;
import com.realestate.erp.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private CompanyRepository companyRepository;
    @Mock private UserAccountRepository userAccountRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private ApplicationConfigService applicationConfigService;
    @Mock private ActivityLogService activityLogService;

    @InjectMocks
    private AuthServiceImpl authService;

    private Company company;
    private UserAccount user;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setId(1L);
        company.setPublicId(UUID.randomUUID());
        company.setCompanyCode("DEMO001");
        company.setCompanyName("Demo");

        user = new UserAccount();
        user.setId(10L);
        user.setPublicId(UUID.randomUUID());
        user.setCompany(company);
        user.setUsername("admin");
        user.setEmail("admin@demo-realty.com");
        user.setPasswordHash("hashed");
        user.setFirstName("Demo");
        user.setLastName("Admin");
        user.setStatus(UserStatus.ACTIVE);
        user.setActive(true);
        Role role = new Role();
        role.setCode("COMPANY_ADMIN");
        user.setRoles(Set.of(role));
    }

    @Test
    void loginReturnsTokensForValidCredentials() {
        when(companyRepository.findByCompanyCodeAndDeletedAtIsNull("DEMO001")).thenReturn(Optional.of(company));
        when(userAccountRepository.findWithAccessByCompanyIdAndLogin(1L, "admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("ChangeMe@123", "hashed")).thenReturn(true);

        AuthenticatedUser principal = AuthenticatedUser.builder()
                .userId(10L)
                .userPublicId(user.getPublicId())
                .companyId(1L)
                .companyPublicId(company.getPublicId())
                .companyCode("DEMO001")
                .username("admin")
                .email(user.getEmail())
                .password("hashed")
                .active(true)
                .locked(false)
                .authorities(Set.of(new SimpleGrantedAuthority("ROLE_COMPANY_ADMIN")))
                .build();
        when(userDetailsService.toAuthenticatedUser(user)).thenReturn(principal);
        when(jwtTokenProvider.generateAccessToken(principal)).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(principal)).thenReturn("refresh-token");
        when(jwtTokenProvider.getAccessTokenExpirationMs()).thenReturn(900000L);
        when(jwtTokenProvider.getRefreshTokenExpirationMs()).thenReturn(604800000L);
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AuthTokenResponseDto response = authService.login(
                new LoginRequestDto("DEMO001", "admin", "ChangeMe@123"),
                "127.0.0.1",
                "JUnit");

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.username()).isEqualTo("admin");
        verify(activityLogService).logLogin("127.0.0.1", "JUnit");
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void loginRejectsInvalidPasswordAndIncrementsFailures() {
        when(companyRepository.findByCompanyCodeAndDeletedAtIsNull("DEMO001")).thenReturn(Optional.of(company));
        when(userAccountRepository.findWithAccessByCompanyIdAndLogin(1L, "admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        when(applicationConfigService.getInt(anyString(), eq(5))).thenReturn(5);
        when(userAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> authService.login(
                new LoginRequestDto("DEMO001", "admin", "wrong-password"),
                "127.0.0.1",
                "JUnit"))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_CREDENTIALS);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(captor.capture());
        assertThat(captor.getValue().getFailedLoginAttempts()).isEqualTo(1);
    }
}
