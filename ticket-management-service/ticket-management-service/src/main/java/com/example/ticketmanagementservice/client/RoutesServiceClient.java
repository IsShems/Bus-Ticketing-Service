package com.example.ticketmanagementservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import com.example.ticketmanagementservice.exception.ResourceNotFoundException;

import java.util.UUID;

@Component
public class RoutesServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String routesServiceUrl;

    public RoutesServiceClient(@Value("${routes.service.url}") String routesServiceUrl) {
        this.routesServiceUrl = routesServiceUrl;
    }

    public boolean tripExists(UUID tripId) {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    routesServiceUrl + "/trips/" + tripId,
                    String.class
            );

            if (!HttpStatus.OK.equals(response.getStatusCode())) {
                throw new ResourceNotFoundException("Trip not found: " + tripId);
            }

            return true;
        } catch (RestClientException exception) {
            throw new ResourceNotFoundException("Trip not found: " + tripId, exception);
        }
    }
}