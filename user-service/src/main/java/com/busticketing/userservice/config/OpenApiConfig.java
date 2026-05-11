package com.busticketing.userservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
<<<<<<< HEAD
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

=======
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

>>>>>>> origin/master
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userServiceOpenAPI() {
        return new OpenAPI()
<<<<<<< HEAD
                .servers(List.of(new Server().url("https://bookish-umbrella-9g7x594vrggfp5pr-8081.app.github.dev")))
=======
>>>>>>> origin/master
                .info(new Info()
                        .title("User Service API")
                        .description("API for managing users in the bus ticketing system")
                        .version("1.0.0"));
    }
}
