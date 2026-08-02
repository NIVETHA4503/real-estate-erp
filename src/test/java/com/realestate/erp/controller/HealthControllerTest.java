package com.realestate.erp.controller;

import com.realestate.erp.config.AppProperties;
import com.realestate.erp.dto.HealthResponseDto;
import com.realestate.erp.service.HealthService;
import com.realestate.erp.util.DateTimeUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class HealthControllerTest {

    @Mock
    private HealthService healthService;

    @Mock
    private AppProperties appProperties;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        HealthController controller = new HealthController(healthService, appProperties);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        when(appProperties.name()).thenReturn("Real Estate ERP");
        when(appProperties.version()).thenReturn("1.0.0");
        when(healthService.getHealth(anyString(), anyString()))
                .thenReturn(new HealthResponseDto("UP", "Real Estate ERP", "1.0.0", DateTimeUtils.nowUtc()));

        mockMvc.perform(get("/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"));
    }
}
