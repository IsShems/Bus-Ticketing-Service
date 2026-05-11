package com.example.ticketmanagementservice.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ticketManagementOpenAPI() {
        return new OpenAPI()
                .servers(List.of(new Server().url("https://bookish-umbrella-9g7x594vrggfp5pr-8082.app.github.dev")))
                .info(new Info()
                        .title("Ticket Management Service API")
                        .description("API for managing tickets")
                        .version("1.0.0"));
    }
}