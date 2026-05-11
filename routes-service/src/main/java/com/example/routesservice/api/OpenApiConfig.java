package com.example.routesservice.api;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
<<<<<<< HEAD
import io.swagger.v3.oas.models.servers.Server;
=======
>>>>>>> origin/master
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

<<<<<<< HEAD
import java.util.List;

=======
>>>>>>> origin/master
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
<<<<<<< HEAD
                .servers(List.of(new Server().url("https://bookish-umbrella-9g7x594vrggfp5pr-8080.app.github.dev")))
=======
>>>>>>> origin/master
                .info(new Info()
                        .title("Routes Service API")
                        .version("1.0")
                        .description("Bus routes and scheduled trips service")
                        .contact(new Contact().name("Routes Service Team")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
