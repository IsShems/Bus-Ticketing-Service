package com.busticketing.userservice.controller;

import com.busticketing.userservice.dto.ChangePasswordRequest;
import com.busticketing.userservice.dto.CreateUserRequest;
import com.busticketing.userservice.dto.UpdateUserRequest;
import com.busticketing.userservice.dto.UserResponse;
import com.busticketing.userservice.exception.GlobalExceptionHandler;
import com.busticketing.userservice.exception.InvalidPasswordException;
import com.busticketing.userservice.exception.UserNotFoundException;
import com.busticketing.userservice.service.CustomUserDetailsService;
import com.busticketing.userservice.service.JwtService;
import com.busticketing.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @WithMockUser
    void should_return_created_user_when_create_user_request_is_valid() throws Exception {
        UUID id = UUID.randomUUID();

        CreateUserRequest request = new CreateUserRequest();
        request.setFirstName("Created");
        request.setLastName("User");
        request.setEmail("created@user.com");
        request.setPassword("password123");

        UserResponse response = UserResponse.builder()
                .id(id)
                .firstName("Created")
                .lastName("User")
                .email("created@user.com")
                .build();

        Mockito.when(userService.createUser(any(CreateUserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/users")
                        .with(csrf())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("created@user.com"));
    }

    @Test
    @WithMockUser
    void should_return_user_when_user_exists() throws Exception {
        UUID id = UUID.randomUUID();

        UserResponse response = UserResponse.builder()
                .id(id)
                .firstName("User")
                .lastName("Exists")
                .email("user@exists.com")
                .build();

        Mockito.when(userService.getUser(id)).thenReturn(response);

        mockMvc.perform(get("/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    @WithMockUser
    void should_return_all_users() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(UUID.randomUUID())
                .firstName("All")
                .lastName("Users")
                .email("all@users.com")
                .build();

        Mockito.when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("all@users.com"));
    }

    @Test
    @WithMockUser
    void should_return_updated_user_when_update_request_is_valid() throws Exception {
        UUID id = UUID.randomUUID();

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setEmail("updated@user.com");

        UserResponse response = UserResponse.builder()
                .id(id)
                .firstName("Updated")
                .lastName("User")
                .email("updated@user.com")
                .build();

        Mockito.when(userService.updateUser(eq(id), any(UpdateUserRequest.class))).thenReturn(response);

        mockMvc.perform(put("/users/{id}", id)
                        .with(csrf())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void should_delete_user_when_user_exists() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/users/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(userService).deleteUser(id);
    }

    @Test
    @WithMockUser
    void should_return_not_found_when_user_does_not_exist() throws Exception {
        UUID id = UUID.randomUUID();

        Mockito.when(userService.getUser(id))
                .thenThrow(new UserNotFoundException("User not found with id: " + id));

        mockMvc.perform(get("/users/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser
    void should_change_password_when_request_is_valid() throws Exception {
        UUID id = UUID.randomUUID();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("password123");
        request.setNewPassword("newpassword123");

        mockMvc.perform(put("/users/{id}/password", id)
                        .with(csrf())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        Mockito.verify(userService).changePassword(eq(id), any(ChangePasswordRequest.class));
    }

    @Test
    @WithMockUser
    void should_return_bad_request_when_current_password_is_invalid() throws Exception {
        UUID id = UUID.randomUUID();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrongpassword");
        request.setNewPassword("newpassword123");

        Mockito.doThrow(new InvalidPasswordException("Current password is incorrect"))
                .when(userService)
                .changePassword(eq(id), any(ChangePasswordRequest.class));

        mockMvc.perform(put("/users/{id}/password", id)
                        .with(csrf())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}