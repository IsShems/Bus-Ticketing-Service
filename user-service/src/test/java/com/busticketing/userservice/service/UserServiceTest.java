package com.busticketing.userservice.service;

import com.busticketing.userservice.dto.CreateUserRequest;
import com.busticketing.userservice.dto.UpdateUserRequest;
import com.busticketing.userservice.dto.UserResponse;
import com.busticketing.userservice.exception.EmailAlreadyExistsException;
import com.busticketing.userservice.exception.UserNotFoundException;
import com.busticketing.userservice.filter.JwtAuthFilter;
import com.busticketing.userservice.model.User;
import com.busticketing.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void should_return_created_user_when_email_is_unique() {
        CreateUserRequest request = new CreateUserRequest();
        request.setFirstName("Created");
        request.setLastName("User");
        request.setEmail("created@user.com");
        request.setPassword("password123");
        request.setPhone("5551234");
        request.setAddress("Tallinn");

        UUID id = UUID.randomUUID();

        User savedUser = User.builder()
                .id(id)
                .firstName("Created")
                .lastName("User")
                .email("created@user.com")
                .password("hashedPassword")
                .phone("5551234")
                .address("Tallinn")
                .build();

        when(userRepository.findByEmail("created@user.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.createUser(request);

        assertEquals(id, response.getId());
        assertEquals("Created", response.getFirstName());
        assertEquals("created@user.com", response.getEmail());
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void should_throw_email_already_exists_when_email_is_taken() {
        CreateUserRequest request = new CreateUserRequest();
        request.setFirstName("Created");
        request.setLastName("User");
        request.setEmail("taken@user.com");
        request.setPassword("password123");

        User existingUser = User.builder()
                .id(UUID.randomUUID())
                .email("taken@user.com")
                .password("hashedPassword")
                .build();

        when(userRepository.findByEmail("taken@user.com")).thenReturn(Optional.of(existingUser));

        assertThrows(EmailAlreadyExistsException.class, () -> userService.createUser(request));

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void should_return_user_when_user_exists() {
        UUID id = UUID.randomUUID();

        User user = User.builder()
                .id(id)
                .firstName("Existing")
                .lastName("User")
                .email("existing@user.com")
                .password("hashedPassword")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUser(id);

        assertEquals(id, response.getId());
        assertEquals("Existing", response.getFirstName());
        assertEquals("existing@user.com", response.getEmail());
    }

    @Test
    void should_throw_user_not_found_when_user_does_not_exist() {
        UUID id = UUID.randomUUID();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUser(id));
    }

    @Test
    void should_return_all_users() {
        User user1 = User.builder()
                .id(UUID.randomUUID())
                .firstName("First")
                .lastName("User")
                .email("first@user.com")
                .password("hashedPassword")
                .build();

        User user2 = User.builder()
                .id(UUID.randomUUID())
                .firstName("Second")
                .lastName("User")
                .email("second@user.com")
                .password("hashedPassword")
                .build();

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponse> response = userService.getAllUsers();

        assertEquals(2, response.size());
        assertEquals("first@user.com", response.get(0).getEmail());
        assertEquals("second@user.com", response.get(1).getEmail());
    }

    @Test
    void should_return_updated_user_when_user_exists_and_email_is_available() {
        UUID id = UUID.randomUUID();

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setEmail("updated@user.com");
        request.setPhone("9999");
        request.setAddress("Tartu");

        User existingUser = User.builder()
                .id(id)
                .firstName("Old")
                .lastName("User")
                .email("old@user.com")
                .password("hashedPassword")
                .build();

        User updatedUser = User.builder()
                .id(id)
                .firstName("Updated")
                .lastName("User")
                .email("updated@user.com")
                .password("hashedPassword")
                .phone("9999")
                .address("Tartu")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmail("updated@user.com")).thenReturn(Optional.empty());
        when(userRepository.save(existingUser)).thenReturn(updatedUser);

        UserResponse response = userService.updateUser(id, request);

        assertEquals(id, response.getId());
        assertEquals("Updated", response.getFirstName());
        assertEquals("updated@user.com", response.getEmail());
        assertEquals("9999", response.getPhone());
    }

    @Test
    void should_throw_user_not_found_when_updating_missing_user() {
        UUID id = UUID.randomUUID();

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setEmail("updated@user.com");

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateUser(id, request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void should_throw_email_already_exists_when_updating_to_another_users_email() {
        UUID id = UUID.randomUUID();
        UUID anotherId = UUID.randomUUID();

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setEmail("taken@user.com");

        User existingUser = User.builder()
                .id(id)
                .firstName("Existing")
                .lastName("User")
                .email("old@user.com")
                .password("hashedPassword")
                .build();

        User anotherUser = User.builder()
                .id(anotherId)
                .email("taken@user.com")
                .password("hashedPassword")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmail("taken@user.com")).thenReturn(Optional.of(anotherUser));

        assertThrows(EmailAlreadyExistsException.class, () -> userService.updateUser(id, request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void should_delete_user_when_user_exists() {
        UUID id = UUID.randomUUID();

        User user = User.builder()
                .id(id)
                .firstName("Delete")
                .lastName("User")
                .email("delete@user.com")
                .password("hashedPassword")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        userService.deleteUser(id);

        verify(userRepository).delete(user);
    }

    @Test
    void should_throw_user_not_found_when_deleting_missing_user() {
        UUID id = UUID.randomUUID();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(id));

        verify(userRepository, never()).delete(any(User.class));
    }
}
