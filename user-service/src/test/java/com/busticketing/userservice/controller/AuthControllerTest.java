package com.busticketing.userservice.controller;

import com.busticketing.userservice.dto.LoginRequest;
import com.busticketing.userservice.exception.GlobalExceptionHandler;
import com.busticketing.userservice.model.User;
import com.busticketing.userservice.service.CustomUserDetailsService;
import com.busticketing.userservice.service.JwtService;
import com.busticketing.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserService userService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @WithMockUser
    void should_return_token_when_login_credentials_are_valid() throws Exception {
        UUID userId = UUID.randomUUID();

        LoginRequest request = new LoginRequest();
        request.setEmail("test@user.com");
        request.setPassword("password123");

        Authentication authentication = mock(Authentication.class);

        User user = User.builder()
                .id(userId)
                .email("test@user.com")
                .password("hashedPassword")
                .build();

        when(authentication.getName()).thenReturn("test@user.com");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(userService.getUserByEmail("test@user.com"))
                .thenReturn(user);

        when(jwtService.generateToken("test@user.com", userId))
                .thenReturn("jwt-token");

        mockMvc.perform(post("/auth/login")
                        .with(csrf())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void should_return_unauthorized_when_login_credentials_are_invalid() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@user.com");
        request.setPassword("wrongpassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/auth/login")
                        .with(csrf())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
