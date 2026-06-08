package com.example.ticketmanagementservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import com.example.ticketmanagementservice.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class RoutesServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(RoutesServiceClient.class);
    private final RestTemplate restTemplate = new RestTemplate();
    private final String routesServiceUrl;

    public RoutesServiceClient(@Value("${routes.service.url}") String routesServiceUrl) {
        this.routesServiceUrl = routesServiceUrl;
        logger.info("RoutesServiceClient configured with base URL: {}", this.routesServiceUrl);
    }

    public boolean tripExists(Long tripId) {
        String url = routesServiceUrl + "/trips/" + tripId;
        logger.debug("Validating trip via GET {}", url);
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            if (!HttpStatus.OK.equals(response.getStatusCode())) {
                throw new ResourceNotFoundException("Trip not found: " + tripId);
            }
            return true;
        } catch (RestClientException exception) {
            logger.error("Error calling routes-service for trip {} at {}", tripId, url, exception);
            throw new ResourceNotFoundException("Trip not found: " + tripId, exception);
        }
    }
}
