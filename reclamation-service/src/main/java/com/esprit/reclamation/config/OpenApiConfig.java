package com.esprit.reclamation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reclamationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Reclamation Service API")
                        .description("API REST pour la gestion des réclamations clients, suivi des statuts et échanges")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ESPRIT")
                                .email("contact@esprit.tn")));
    }
}
