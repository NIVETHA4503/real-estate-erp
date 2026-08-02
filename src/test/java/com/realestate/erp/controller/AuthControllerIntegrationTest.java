package com.realestate.erp.controller;

import com.realestate.erp.dto.auth.LoginRequestDto;
import com.realestate.erp.dto.auth.LogoutRequestDto;
import com.realestate.erp.dto.auth.RefreshTokenRequestDto;
import com.realestate.erp.entity.Company;
import com.realestate.erp.entity.Permission;
import com.realestate.erp.entity.Role;
import com.realestate.erp.entity.UserAccount;
import com.realestate.erp.enums.CompanyStatus;
import com.realestate.erp.enums.SubscriptionPlan;
import com.realestate.erp.enums.UserStatus;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.repository.PermissionRepository;
import com.realestate.erp.repository.RoleRepository;
import com.realestate.erp.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JsonMapper jsonMapper;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private UserAccountRepository userAccountRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PermissionRepository permissionRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Company company;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setCompanyCode("TEST001");
        company.setCompanyName("Test Realty");
        company.setEmail("admin@test.com");
        company.setTimezone("UTC");
        company.setCurrency("INR");
        company.setSubscriptionPlan(SubscriptionPlan.FREE);
        company.setStatus(CompanyStatus.ACTIVE);
        company = companyRepository.save(company);

        Permission permission = new Permission();
        permission.setCode("COMPANY_READ");
        permission.setName("View company");
        permission.setModule("COMPANY");
        permission = permissionRepository.save(permission);

        Role role = new Role();
        role.setCode("COMPANY_ADMIN");
        role.setName("Company Admin");
        role.setSystemRole(true);
        role.setPermissions(Set.of(permission));
        role = roleRepository.save(role);

        UserAccount user = new UserAccount();
        user.setCompany(company);
        user.setUsername("admin");
        user.setEmail("admin@test.com");
        user.setPasswordHash(passwordEncoder.encode("ChangeMe@123"));
        user.setFirstName("Test");
        user.setLastName("Admin");
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(role));
        userAccountRepository.save(user);
    }

    @Test
    void loginRefreshMeAndLogoutFlow() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(
                                new LoginRequestDto("TEST001", "admin", "ChangeMe@123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn();

        var loginJson = jsonMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken = loginJson.get("data").get("accessToken").stringValue();
        String refreshToken = loginJson.get("data").get("refreshToken").stringValue();

        mockMvc.perform(get("/v1/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.companyCode").value("TEST001"));

        MvcResult refreshResult = mockMvc.perform(post("/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new RefreshTokenRequestDto(refreshToken))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        String newRefresh = jsonMapper.readTree(refreshResult.getResponse().getContentAsString())
                .get("data").get("refreshToken").stringValue();
        assertThat(newRefresh).isNotBlank();

        mockMvc.perform(post("/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new LogoutRequestDto(newRefresh))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void loginValidationFailsForBlankFields() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"companyCode":"","usernameOrEmail":"","password":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void meRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }
}
