package com.parkingspace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkingspace.dto.request.LoginRequest;
import com.parkingspace.dto.request.RegisterRequest;
import com.parkingspace.dto.response.AuthResponse;
import com.parkingspace.enums.UserRole;
import com.parkingspace.exception.BusinessRuleViolationException;
import com.parkingspace.exception.DuplicateResourceException;
import com.parkingspace.security.CustomUserDetailsService;
import com.parkingspace.security.JwtService;
import com.parkingspace.security.SecurityConfig;
import com.parkingspace.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerHomeowner_Returns201WithToken() throws Exception {
        UUID userId = UUID.randomUUID();
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Jane Homeowner")
                .email("jane@example.com")
                .password("StrongPass123!")
                .role(UserRole.HOMEOWNER)
                .build();

        AuthResponse response = AuthResponse.builder()
                .accessToken("jwt-token")
                .userId(userId)
                .email("jane@example.com")
                .fullName("Jane Homeowner")
                .role(UserRole.HOMEOWNER)
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.data.role").value("HOMEOWNER"));
    }

    @Test
    void registerDuplicateEmail_Returns409() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Jane Homeowner")
                .email("jane@example.com")
                .password("StrongPass123!")
                .role(UserRole.HOMEOWNER)
                .build();

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new DuplicateResourceException("An account with this email already exists"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Duplicate Resource"));
    }

    @Test
    void registerAdminRole_Returns422() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Admin User")
                .email("admin@example.com")
                .password("StrongPass123!")
                .role(UserRole.ADMIN)
                .build();

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new BusinessRuleViolationException("Self-registration as ADMIN is not allowed"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Business Rule Violation"));
    }

    @Test
    void login_ValidCredentials_Returns200WithToken() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("jane@example.com")
                .password("StrongPass123!")
                .build();

        AuthResponse response = AuthResponse.builder()
                .accessToken("jwt-token")
                .userId(UUID.randomUUID())
                .email("jane@example.com")
                .fullName("Jane Homeowner")
                .role(UserRole.HOMEOWNER)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token"));
    }

    @Test
    void login_InvalidCredentials_Returns401() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("jane@example.com")
                .password("WrongPass!")
                .build();

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }
}
