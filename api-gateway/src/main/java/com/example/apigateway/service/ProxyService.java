package com.example.apigateway.service;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * ProxyService handles all HTTP request forwarding from the gateway to backend microservices.
 *
 * Responsibilities:
 * - Route requests to the appropriate service based on URL path
 * - Forward HTTP headers while filtering sensitive ones
 * - Log all forwarded requests for debugging and monitoring
 * - Handle downstream service errors gracefully
 *
 * No business logic is performed in this service - it only proxies requests.
 */
@Service
public class ProxyService {

    private static final Logger logger = LoggerFactory.getLogger(ProxyService.class);
    private static final List<String> IGNORED_REQUEST_HEADERS = List.of("host", "content-length");
    private static final List<String> IGNORED_RESPONSE_HEADERS = List.of("transfer-encoding", "connection", "content-length");

    private final RestTemplate restTemplate;
    private final String routesServiceUrl;
    private final String ticketServiceUrl;
    private final String userServiceUrl;
    private final String notificationServiceUrl;

    public ProxyService(
            RestTemplate restTemplate,
            @Value("${routes.service.url}") String routesServiceUrl,
            @Value("${tickets.service.url}") String ticketServiceUrl,
            @Value("${users.service.url}") String userServiceUrl,
            @Value("${notifications.service.url}") String notificationServiceUrl
    ) {
        this.restTemplate = restTemplate;
        this.routesServiceUrl = routesServiceUrl;
        this.ticketServiceUrl = ticketServiceUrl;
        this.userServiceUrl = userServiceUrl;
        this.notificationServiceUrl = notificationServiceUrl;

        logger.info("Initializing API Gateway with service URLs:");
        logger.info("  - Routes Service: {}", this.routesServiceUrl);
        logger.info("  - Ticket Service: {}", this.ticketServiceUrl);
        logger.info("  - User Service: {}", this.userServiceUrl);
        logger.info("  - Notification Service: {}", this.notificationServiceUrl);
    }

    public ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
        String requestPath = request.getRequestURI();
        String method = request.getMethod();
        String targetBaseUrl = resolveServiceUrl(requestPath);
        String targetPath = requestPath.substring("/api".length());
        String queryString = request.getQueryString();
        String targetUrl = targetBaseUrl + targetPath + (queryString == null || queryString.isBlank() ? "" : "?" + queryString);

        HttpHeaders headers = extractRequestHeaders(request);
        byte[] requestBody = body == null ? new byte[0] : body;

        logger.info("[GATEWAY] {} {} -> {} (forwarding to downstream service)", method, requestPath, targetUrl);

        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    URI.create(targetUrl),
                    HttpMethod.valueOf(method.toUpperCase(Locale.ROOT)),
                    new HttpEntity<>(requestBody, headers),
                    byte[].class
            );

            logger.info("[GATEWAY] {} {} returned {}", method, requestPath, response.getStatusCode());

            if (containsHtml(response.getHeaders(), response.getBody())) {
                logger.warn("[GATEWAY] Downstream HTML response blocked for {} {}", method, requestPath);
                return jsonBadGateway("Downstream service returned HTML instead of JSON");
            }

            HttpHeaders responseHeaders = filterResponseHeaders(response.getHeaders());
            return new ResponseEntity<>(response.getBody(), responseHeaders, response.getStatusCode());
        } catch (HttpStatusCodeException exception) {
            logger.warn("[GATEWAY] {} {} failed: {} {}", method, targetUrl, exception.getStatusCode(), exception.getMessage());

            if (containsHtml(exception.getResponseHeaders(), exception.getResponseBodyAsByteArray())) {
                logger.warn("[GATEWAY] Downstream HTML error response blocked for {} {}", method, requestPath);
                return jsonBadGateway("Downstream service returned HTML error page");
            }

            HttpHeaders responseHeaders = filterResponseHeaders(exception.getResponseHeaders());
            return new ResponseEntity<>(exception.getResponseBodyAsByteArray(), responseHeaders, exception.getStatusCode());
        } catch (Exception exception) {
            logger.error("[GATEWAY] Unexpected error forwarding {} {}: {}", method, targetUrl, exception.getMessage(), exception);
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Gateway error: " + exception.getMessage());
        }
    }

    private String resolveServiceUrl(String requestPath) {
        if (requestPath.startsWith("/api/routes") || requestPath.startsWith("/api/trips") || requestPath.startsWith("/api/locations")) {
            logger.debug("Routing {} to routes-service", requestPath);
            return routesServiceUrl;
        }

        if (requestPath.startsWith("/api/tickets")) {
            logger.debug("Routing {} to ticket-management-service", requestPath);
            return ticketServiceUrl;
        }

        if (requestPath.startsWith("/api/users") || requestPath.startsWith("/api/auth")) {
            logger.debug("Routing {} to user-service", requestPath);
            return userServiceUrl;
        }

        if (requestPath.startsWith("/api/notifications")) {
            logger.debug("Routing {} to notification-service", requestPath);
            return notificationServiceUrl;
        }

        logger.warn("No route configured for path: {}", requestPath);
        throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "No route configured for " + requestPath);
    }

    private HttpHeaders extractRequestHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        var names = request.getHeaderNames();

        while (names.hasMoreElements()) {
            String headerName = names.nextElement();
            if (IGNORED_REQUEST_HEADERS.contains(headerName.toLowerCase(Locale.ROOT))) {
                logger.debug("Skipping header: {}", headerName);
                continue;
            }
            var values = request.getHeaders(headerName);
            while (values.hasMoreElements()) {
                headers.add(headerName, values.nextElement());
            }
        }

        return headers;
    }

    private HttpHeaders filterResponseHeaders(HttpHeaders sourceHeaders) {
        HttpHeaders headers = new HttpHeaders();
        if (sourceHeaders == null) {
            return headers;
        }

        sourceHeaders.forEach((name, values) -> {
            if (IGNORED_RESPONSE_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
                logger.debug("Filtering response header: {}", name);
                return;
            }
            headers.put(name, values);
        });

        return headers;
    }

    private boolean containsHtml(HttpHeaders headers, byte[] body) {
        if (headers != null && headers.getContentType() != null) {
            String contentType = headers.getContentType().toString().toLowerCase(Locale.ROOT);
            if (contentType.contains("text/html") || contentType.contains("application/xhtml+xml")) {
                return true;
            }
        }

        if (body == null || body.length == 0) {
            return false;
        }

        String snippet = new String(body, StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
        return snippet.startsWith("<html") || snippet.startsWith("<!doctype html") || snippet.contains("<body");
    }

    private ResponseEntity<byte[]> jsonBadGateway(String message) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json");
        byte[] body = ("{\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        return new ResponseEntity<>(body, headers, org.springframework.http.HttpStatus.BAD_GATEWAY);
    }
}