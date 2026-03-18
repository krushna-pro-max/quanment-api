package com.bridge.quanment.controller;

import com.bridge.quanment.config.SecurityConfig;
import com.bridge.quanment.filter.JwtAuthenticationFilter;
import com.bridge.quanment.model.dto.QuantityDTO;
import com.bridge.quanment.service.JwtService;
import com.bridge.quanment.service.QuantityMeasurementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for QuantityMeasurementController with mock security.
 */
@WebMvcTest(QuantityMeasurementController.class)
@Import(SecurityConfig.class)
@WithMockUser
class QuantityMeasurementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuantityMeasurementService service;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setupSecurityMock() throws ServletException, IOException {
        doAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            HttpServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void createMeasurement_ShouldReturn201() throws Exception {
        QuantityDTO dto = new QuantityDTO(5.0, "FEET", "LENGTH", "ADD");
        when(service.createMeasurement(any())).thenReturn(dto);

        mockMvc.perform(post("/measurements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }
}
