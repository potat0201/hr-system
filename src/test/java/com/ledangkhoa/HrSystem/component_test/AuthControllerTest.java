package com.ledangkhoa.HrSystem.component_test;

import com.ledangkhoa.HrSystem.modules.auth.controller.AuthController;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LoginRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.request.LogoutRequest;
import com.ledangkhoa.HrSystem.modules.auth.dto.response.AuthenticationResponse;
import com.ledangkhoa.HrSystem.modules.auth.service.AuthenticationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private Logger logger;

    @MockBean
    private AuthenticationService authenticationService;

    @Test
    @DisplayName("Login")
    public void login() throws Exception {
        // GIVEN
        AuthenticationResponse authResponse = AuthenticationResponse.builder()
                .accessToken("access-token-example")
                .refreshToken("refresh-token-example")
                .deviceInfo("Chrome - Windows")
                .build();
        given(authenticationService.login(any(LoginRequest.class))).willReturn(authResponse);

        // WHEN
        LoginRequest loginRequest = LoginRequest.builder()
                .username("khoadd")
                .password("khoadau")
                .build();
        String requestJson = objectMapper.writeValueAsString(loginRequest);

        // THEN
        mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson))
                .andExpect(jsonPath("$.result.accessToken").value("access-token-example"))
                .andExpect(jsonPath("$.result.refreshToken").value("refresh-token-example"));
    }

    @Test
    @DisplayName("Logout")
    public void logout() throws Exception {
        // Given
        given(authenticationService.logout(any(LogoutRequest.class))).willReturn(true);

        // When
        LogoutRequest logoutRequest = LogoutRequest.builder()
                .accessToken("access-token-example")
                .refreshToken("refresh-token-example")
                .build();
        String requestJson = objectMapper.writeValueAsString(logoutRequest);

        // Then
        mockMvc.perform(post("/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(jsonPath("$.result").value(true));
    }
}
