package com.awd.conference.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Informations générales affichées en haut de Swagger UI. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI conferenceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Conference API")
                        .version("1.0.0")
                        .description("API REST monolithique Spring Boot pour gérer les conférences et leurs organisateurs. "
                                + "Consommée par le front Angular (http://localhost:4200).")
                        .contact(new Contact().name("Module AWD - ESPRIT")))
                .servers(List.of(new Server().url("http://localhost:8081").description("Serveur local")));
    }
}
