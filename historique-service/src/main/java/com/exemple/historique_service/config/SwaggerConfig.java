package com.exemple.historique_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI calculOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Calcul Service API")
                .description("Les quatre opérations de la calculatrice")
                .version("1.0.0"));
    }
}