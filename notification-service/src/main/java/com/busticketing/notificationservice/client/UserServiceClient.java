package com.busticketing.notificationservice.client;

import com.busticketing.notificationservice.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final RestClient restClient = RestClient.create();

    @Value("${services.user-service.url}")
    private String userServiceUrl;

    public UserResponse getUserById(UUID userId) {
        return restClient.get()
                .uri(userServiceUrl + "/{id}", userId)
                .retrieve()
                .body(UserResponse.class);
    }
}