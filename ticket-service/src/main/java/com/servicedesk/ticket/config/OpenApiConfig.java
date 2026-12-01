package com.servicedesk.ticket.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadata shown at the top of Swagger UI.
 * Endpoints and schemas are discovered automatically by springdoc.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ticketServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Ticket Service API")
                .version("v1")
                .description("Manages service desk tickets. Part of the Service Desk microservices system."));
    }
}
