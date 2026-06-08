package com.example.routesservice.api;

import com.example.routesservice.api.dto.RouteResponse;
import com.example.routesservice.api.dto.StopResponse;
import com.example.routesservice.api.dto.TripResponse;
import com.example.routesservice.domain.TripStatus;
import com.example.routesservice.security.JwtAuthFilter;
import com.example.routesservice.security.JwtService;
import com.example.routesservice.security.SecurityConfig;
import com.example.routesservice.service.RouteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RoutesController.class)
@Import({ApiExceptionHandler.class, SecurityConfig.class, JwtAuthFilter.class, JwtService.class})
class RoutesControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RouteService routeService;

    @Test
    void homeShouldReturnStatusMessage() throws Exception {
        mockMvc.perform(get("/").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andExpect(content().string("Routes service is up"));
    }

    @Test
    void getRoutesShouldReturnOk() throws Exception {
        when(routeService.getRoutes()).thenReturn(List.of(
                new RouteResponse(1L, true, "Tallinn", "Tartu", 2)
        ));

        mockMvc.perform(get("/routes").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].departureCity").value("Tallinn"))
                .andExpect(jsonPath("$[0].arrivalCity").value("Tartu"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createRouteShouldReturnCreated() throws Exception {
        when(routeService.createRoute(any())).thenReturn(new RouteResponse(10L, true, "A", "B", 2));

        String requestBody = """
                {
                  "active": true,
                  "stops": [
                    {"station":"A","stopOrder":0,"arrivalOffsetMinutes":0},
                    {"station":"B","stopOrder":1,"arrivalOffsetMinutes":60}
                  ]
                }
                """;

        mockMvc.perform(post("/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.departureCity").value("A"))
                .andExpect(jsonPath("$.arrivalCity").value("B"));
    }

    @Test
    void getRouteStopsShouldReturnOk() throws Exception {
        when(routeService.getStopsForRoute(1L)).thenReturn(List.of(
                new StopResponse(100L, "Tallinn", 0, 0),
                new StopResponse(101L, "Tartu", 1, 120)
        ));

        mockMvc.perform(get("/routes/1/stops").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].station").value("Tallinn"))
                .andExpect(jsonPath("$[1].station").value("Tartu"));
    }

    @Test
    void getRouteStopsShouldReturnNotFound() throws Exception {
        when(routeService.getStopsForRoute(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Route not found: 99"));

        mockMvc.perform(get("/routes/99/stops").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Route not found: 99"))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void getTripsShouldReturnOk() throws Exception {
        when(routeService.getTrips(eq("Tallinn"), eq("Tartu"), any(), any())).thenReturn(List.of(
                new TripResponse(5L, 1L, "Tallinn", "Tartu", LocalDateTime.parse("2030-01-01T10:00:00"), "BUS-1", "Driver", TripStatus.SCHEDULED)
        ));

        mockMvc.perform(get("/trips")
                        .queryParam("fromStation", "Tallinn")
                        .queryParam("toStation", "Tartu")
                        .queryParam("fromDeparture", "2030-01-01T00:00:00")
                        .queryParam("toDeparture", "2030-01-02T00:00:00")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].busNumber").value("BUS-1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTripShouldReturnCreated() throws Exception {
        when(routeService.createTrip(any())).thenReturn(
                new TripResponse(6L, 1L, "Tallinn", "Tartu", LocalDateTime.parse("2030-01-01T10:00:00"), "BUS-2", "Driver B", TripStatus.SCHEDULED)
        );

        String body = """
                {
                  "routeId": 1,
                  "departureTime": "2030-01-01T10:00:00",
                  "busNumber": "BUS-2",
                  "driver": "Driver B"
                }
                """;

        mockMvc.perform(post("/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateTripShouldReturnOk() throws Exception {
        when(routeService.updateTrip(eq(7L), any())).thenReturn(
                new TripResponse(7L, 1L, "Tallinn", "Tartu", LocalDateTime.parse("2030-01-01T11:00:00"), "BUS-3", "Driver C", TripStatus.DELAYED)
        );

        String body = """
                {
                  "status": "DELAYED",
                  "busNumber": "BUS-3"
                }
                """;

        mockMvc.perform(put("/trips/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.status").value("DELAYED"));
    }

    @Test
    void getLocationsShouldReturnOk() throws Exception {
        when(routeService.getLocations()).thenReturn(List.of("Tallinn", "Tartu"));

        mockMvc.perform(get("/locations").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Tallinn"))
                .andExpect(jsonPath("$[1]").value("Tartu"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deactivateRouteShouldReturnNoContent() throws Exception {
        doNothing().when(routeService).deactivateRoute(8L);

        mockMvc.perform(delete("/routes/8"))
                .andExpect(status().isNoContent());
    }
}
