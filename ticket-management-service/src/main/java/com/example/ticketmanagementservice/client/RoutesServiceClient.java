package com.example.ticketmanagementservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import com.example.ticketmanagementservice.exception.ResourceNotFoundException;

<<<<<<< HEAD
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
=======
import java.util.UUID;
>>>>>>> origin/master

@Component
public class RoutesServiceClient {

<<<<<<< HEAD
    private static final Logger logger = LoggerFactory.getLogger(RoutesServiceClient.class);
=======
>>>>>>> origin/master
    private final RestTemplate restTemplate = new RestTemplate();
    private final String routesServiceUrl;

    public RoutesServiceClient(@Value("${routes.service.url}") String routesServiceUrl) {
        this.routesServiceUrl = routesServiceUrl;
<<<<<<< HEAD
        logger.info("RoutesServiceClient configured with base URL: {}", this.routesServiceUrl);
    }

    public boolean tripExists(Long tripId) {
        String url = routesServiceUrl + "/trips/" + tripId;
        logger.debug("Validating trip via GET {}", url);

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            logger.debug("routes-service response for trip {}: status={}, body={}", tripId, response.getStatusCode(), response.getBody());

            if (!HttpStatus.OK.equals(response.getStatusCode())) {
                logger.warn("Trip {} not found in routes-service, status={}", tripId, response.getStatusCode());
=======
    }

    public boolean tripExists(UUID tripId) {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    routesServiceUrl + "/trips/" + tripId,
                    String.class
            );

            if (!HttpStatus.OK.equals(response.getStatusCode())) {
>>>>>>> origin/master
                throw new ResourceNotFoundException("Trip not found: " + tripId);
            }

            return true;
        } catch (RestClientException exception) {
<<<<<<< HEAD
            logger.error("Error calling routes-service for trip {} at {}", tripId, url, exception);
=======
>>>>>>> origin/master
            throw new ResourceNotFoundException("Trip not found: " + tripId, exception);
        }
    }
}